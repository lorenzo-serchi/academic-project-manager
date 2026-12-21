/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user;

import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification.userDbIdIsIn;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.UnhandledOptionalFieldException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.query.JpaQuery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.UserQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.UserEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User.UserLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User_;

@TransactionScoped
public class JpaUserRepository extends JpaAbstractRepository<User, UserIdExt, UserLoadableField>
    implements UserRepository, UserQueryRepository {

  private final JpaUserSpecificationMapper specificationMapper;
  private final JpaUserSortRuleMapper sortRuleMapper;
  private final JpaUserProjectionBundle defaultProjectionBundle;

  @Inject
  public JpaUserRepository(
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaUserSpecificationMapper specificationMapper,
      @Nonnull JpaUserSortRuleMapper sortRuleMapper,
      @Nonnull JpaUserProjectionBundle defaultProjectionBundle,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config) {
    super(User.class, UserSpecification::userIdIs, null, specificationMapper, jpaUtils, config, em);
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
  }

  @Override
  public @Nonnull CursoredPage<UserEntityDto> findAll(@Nonnull UserListQuery query) {
    final var optionalFieldsJob = OptionalFieldsJob.from(query).build();

    // fetch the page of teams with a partial projection
    final CursoredPage<UserEntityDtoPartial> partialUsersPage =
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            optionalFieldsJob,
            User.class);

    // fetch missing data
    final Set<Long> userDbIds = partialUsersPage.getFieldSet(UserEntityDtoPartial::id);
    Map<Long, Set<UserRole>> rolesMap = null;
    for (UserListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
      switch (fieldToInclude) {
        case ROLES -> findRolesGroupedByUsersMatching(userDbIdIsIn(userDbIds));
        default -> throw new UnhandledOptionalFieldException(fieldToInclude);
      }
    }

    // build the complete page
    return toCompletePage(partialUsersPage, rolesMap);
  }

  private @Nonnull CursoredPage<UserEntityDto> toCompletePage(
      @Nonnull CursoredPage<UserEntityDtoPartial> partialUsersPage,
      @Nullable Map<Long, Set<UserRole>> rolesMap) {
    return CursoredPage.mappingFrom(
        partialUsersPage,
        partialUser ->
            partialUser
                .toCompleteDtoBuilder()
                .roles(rolesMap != null ? rolesMap.get(partialUser.id()) : null)
                .email(partialUser.email())
                .emailVerified(partialUser.emailVerified())
                .contactEmail(partialUser.contactEmail())
                .contactPhone(partialUser.contactPhone())
                .about(partialUser.about())
                .summary(partialUser.summary())
                .profilePicture(partialUser.profilePicture())
                .build());
  }

  private @Nonnull Map<Long, Set<UserRole>> findRolesGroupedByUsersMatching(
      @Nonnull Specification<User> userSpecification) {
    return JpaQuery.from(User.class, em)
        .project(
            (user, ctx) ->
                JpaBasicProjection.newBuilder()
                    .addSelection(user.get(User_.roles).alias("user_role"))
                    .addSelection(user.get(AbstractBaseEntity_.id).alias("user_id"))
                    .build())
        .filteringBy(
            (user, cb, ctx) ->
                specificationMapper.toCriteriaPredicate(userSpecification, user, cb, ctx))
        .getAllGroupedById(
            (proj, tuple) -> proj.get("user_role", UserRole.class, tuple), "user_id", toSet());
  }

  /** Fetches users from the given user ids and collects them in a map keyed by the id. */
  public @Nonnull Map<UserIdExt, UserEntityDto> findUsersMappedById(
      @Nonnull Set<UserIdExt> userIds) {
    return JpaQuery.from(User.class, em)
        .project(defaultProjectionBundle::projectNonOptionalFields)
        .filteringBy((user, cb, ctx) -> user.get(User_.userId).in(userIds))
        .getAllMappedBy(
            defaultProjectionBundle::extractUserId, defaultProjectionBundle.getEntityDtoExtractor())
        .entrySet()
        .stream()
        .collect(toMap(Entry::getKey, e -> e.getValue().toSummaryDto()));
  }

  @Override
  protected @Nonnull EntityGraph<User> toEntityGraph(@Nonnull Set<UserLoadableField> fieldsToLoad) {
    final EntityGraph<User> graph = em.createEntityGraph(User.class);
    for (UserLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case ROLES -> graph.addAttributeNode(User_.roles);
          };
    }
    return graph;
  }
}
