/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.JoinType;
import jakarta.transaction.TransactionScoped;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.query.JpaQuery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment.JpaAssignmentSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.query.SpaceMemberQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.SpaceMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentAdvisory_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@TransactionScoped
public class JpaSpaceMemberRepository
    extends JpaAbstractRepository<SpaceMember, SpaceMemberIdExt, SpaceMemberLoadableField>
    implements SpaceMemberRepository, SpaceMemberQueryRepository {

  private final Clock clock;
  private final JpaSpaceMemberSpecificationMapper specificationMapper;
  private final JpaSpaceMemberSortRuleMapper sortRuleMapper;
  private final JpaSpaceMemberProjectionBundle defaultProjectionBundle;
  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;

  @Inject
  public JpaSpaceMemberRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaSpaceMemberSpecificationMapper specificationMapper,
      @Nonnull Clock clock,
      @Nonnull JpaSpaceMemberSortRuleMapper sortRuleMapper,
      @Nonnull JpaSpaceMemberProjectionBundle defaultProjectionBundle,
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper) {
    super(
        SpaceMember.class,
        SpaceMemberSpecification::spaceMemberIdIs,
        null,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.clock = clock;
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
  }

  @Override
  public @Nonnull CursoredPage<SpaceMemberEntityDto> findAll(@Nonnull SpaceMemberListQuery query) {
    final var optionalFieldsJob = OptionalFieldsJob.from(query).build();
    return CursoredPage.mappingFrom(
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            optionalFieldsJob,
            SpaceMember.class),
        spaceMemberPartial ->
            spaceMemberPartial
                .toCompleteDtoBuilder()
                .user(
                    spaceMemberPartial.user() != null
                        ? spaceMemberPartial.user().toSummaryDto()
                        : null)
                .spaceId(spaceMemberPartial.spaceId())
                .about(spaceMemberPartial.about())
                .build());
  }

  @Override
  protected @Nonnull EntityGraph<SpaceMember> toEntityGraph(
      @Nonnull Set<SpaceMemberLoadableField> fieldsToLoad) {
    final EntityGraph<SpaceMember> graph = em.createEntityGraph(SpaceMember.class);
    for (SpaceMemberLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case USER -> graph.addAttributeNode(SpaceMember_.user);
            case SPACE -> graph.addAttributeNode(SpaceMember_.space);
          };
    }
    return graph;
  }

  public @Nonnull Map<Long, SpaceMemberEntityDto> findMembershipsForSpaces(
      @Nonnull SpaceSpecification spaceSpecification, @Nonnull UserIdExt userId) {
    return JpaQuery.from(SpaceMember.class, em)
        .filteringBy(
            (spaceMember, cb, ctx) ->
                specificationMapper.toCriteriaPredicate(
                    spaceOfTheSpaceMemberIs(spaceSpecification).and(spaceMemberUserIdIs(userId)),
                    spaceMember,
                    cb,
                    ctx))
        .project(
            (spaceMember, ctx) ->
                JpaBasicProjection.newBuilder()
                    .addSelection(
                        spaceMember
                            .get(SpaceMember_.space)
                            .get(AbstractBaseEntity_.id)
                            .alias("space_id"))
                    .addProjection(
                        defaultProjectionBundle
                            .getProjector()
                            .projectNonOptionalFields(spaceMember, ctx),
                        defaultProjectionBundle.getProjectionType(),
                        "spaceMember")
                    .build())
        .getAllNonNullMappedBy(
            (proj, tuple) -> proj.get("space_id", Long.class, tuple),
            (proj, tuple) -> {
              final SpaceMemberEntityDtoPartial membershipPartial =
                  defaultProjectionBundle
                      .getEntityDtoExtractor()
                      .extractOrNull(
                          proj.getOrNull(
                              "spaceMember", defaultProjectionBundle.getProjectionType()),
                          tuple);
              return membershipPartial != null ? membershipPartial.toSummaryDto() : null;
            });
  }

  public @Nonnull Map<Long, CursoredPage<SpaceMemberEntityDtoPartial>>
      findAllAdvisorsGroupedByAssignmentsMatching(
          @Nonnull AssignmentSpecification assignmentSpecification,
          @Nonnull List<SpaceMemberSortRule> advisorsSortRules,
          @Nonnull Set<SpaceMemberListOptionalField> fieldsToInclude,
          int limitPerPage) {
    return JpaQuery.from(SpaceMember.class, em)
        .project(
            (spaceMember, ctx) ->
                JpaBasicProjection.newBuilder()
                    .addSelection(
                        ctx.join(spaceMember, SpaceMember_.advisories)
                            .get(AssignmentAdvisory_.assignment)
                            .alias("assignmentDbId"))
                    .addProjection(
                        defaultProjectionBundle.projectIncludingFields(
                            spaceMember, ctx, fieldsToInclude),
                        defaultProjectionBundle.getProjectionType(),
                        "advisor")
                    .build())
        .filteringBy(
            (spaceMember, cb, ctx) ->
                ctx.join(spaceMember, SpaceMember_.advisories, JoinType.LEFT)
                    .get(AssignmentAdvisory_.assignment)
                    .get(AbstractBaseEntity_.id)
                    .in(
                        jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                            assignmentSpecification, ctx, cb)))
        .sortingBy(
            (spaceMember, ctx) ->
                sortRuleMapper.toJpaSortRules(
                    new SpaceMemberCursor(clock.instant()),
                    CursorDirection.NEXT,
                    advisorsSortRules,
                    spaceMember,
                    ctx))
        .getCursoredPagesGroupedBy(
            (projection, tuple) -> projection.get("assignmentDbId", Long.class, tuple),
            defaultProjectionBundle::extractEntityDto,
            defaultProjectionBundle::extractCursor,
            limitPerPage);
  }
}
