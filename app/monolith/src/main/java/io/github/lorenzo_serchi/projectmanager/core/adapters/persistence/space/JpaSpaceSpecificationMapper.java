/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Subquery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByCreatedAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByCreatedBefore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByDiscoverable;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByLocked;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByNameContains;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByOrganizerUserIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.BySpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByTextSearch;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;

@ApplicationScoped
public class JpaSpaceSpecificationMapper extends JpaBaseSpecificationMapper<Space, Long> {

  private final JpaUtils jpaUtils;
  private final JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper;

  @Inject
  public JpaSpaceSpecificationMapper(
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper) {
    super(Space.class);
    this.jpaUtils = jpaUtils;
    this.jpaSpaceMemberSpecificationMapper = jpaSpaceMemberSpecificationMapper;
  }

  public @Nonnull Subquery<Long> getSpaceDbIdsMatching(
      @Nonnull Specification<Space> spaceSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        spaceSpecification, space -> space.get(AbstractBaseEntity_.id), Long.class, ctx, cb);
  }

  @Override
  protected final @Nonnull JpaSpecification<Space> toJpaSpecification(
      @Nonnull LeafSpecification<Space> spec) {
    if (spec instanceof SpaceSpecification spaceSpecification) {
      return switch (spaceSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByTextSearch bySearchQuery -> toJpa(bySearchQuery);
        case ByName byName -> toJpa(byName);
        case ByNameContains byNameContains -> toJpa(byNameContains);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByOrganizerUserIdIn byOrganizerUserIdIn -> toJpa(byOrganizerUserIdIn);
        case ByLocked byLocked -> toJpa(byLocked);
        case ByDiscoverable byDiscoverable -> toJpa(byDiscoverable);
        case BySpaceMember bySpaceMember -> toJpa(bySpaceMember);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByIdIn s) {
    return (space, cb, ctx) -> space.get(Space_.spaceId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByDbIdIn s) {
    return (space, cb, ctx) -> space.get(AbstractBaseEntity_.id).in(s.spaceDbIds());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByTombstoned s) {
    return (space, cb, ctx) ->
        s.value()
            ? space.get(Space_.tombstonedAt).isNotNull()
            : space.get(Space_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByTextSearch s) {
    return (space, cb, ctx) ->
        jpaUtils.matchTextSearchQuery(space.get(Space_.searchVector), s.value());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByName s) {
    return (space, cb, ctx) -> cb.equal(space.get(Space_.name), s.value());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByNameContains s) {
    return (space, cb, ctx) -> {
      final Expression<String> spaceName =
          cb.lower(space.get(Space_.name).get(SpaceName_.nameText));

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(spaceName, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByCreatedBefore s) {
    return (space, cb, ct) -> cb.lessThan(space.get(Space_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (space, cb, ctx) -> cb.greaterThanOrEqualTo(space.get(Space_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByOrganizerUserIdIn s) {
    return (space, cb, ctx) ->
        ctx.join(space, Space_.organizer).get(SpaceMember_.userId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByLocked s) {
    return (space, cb, ctx) -> cb.equal(space.get(Space_.locked), s.value());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByDiscoverable s) {
    return (space, cb, ctx) -> cb.equal(space.get(Space_.discoverable), s.value());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull BySpaceMember s) {
    return (space, cb, ctx) ->
        space.in(
            jpaSpaceMemberSpecificationMapper.getSpaceOfSpaceMembersMatching(
                s.spaceMemberSpecification(), ctx, cb));
  }
}
