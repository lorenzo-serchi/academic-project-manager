/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.space;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.ByDiscoverable;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.ByLocked;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.ByMemberOfSpace;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.ByName;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.ByNameContains;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.ByOrganizerIn;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.BySpaceIdIn;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.BySpaceMatchesTextSearch;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName_;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;

@Dependent
public class JpaSpaceSpecificationMapper extends JpaBaseSpecificationMapper<Space> {

  private final JpaUtils jpaUtils;

  @Inject
  public JpaSpaceSpecificationMapper(@Nonnull JpaUtils jpaUtils) {
    this.jpaUtils = jpaUtils;
  }

  protected final @Nonnull JpaSpecification<Space> toJpaSpecification(
      @Nonnull LeafSpecification<Space> spec) {
    if (spec instanceof SpaceSpecification spaceSpecification) {
      return switch (spaceSpecification) {
        case BySpaceIdIn bySpaceIdIn -> toJpa(bySpaceIdIn);
        case ByName byName -> toJpa(byName);
        case ByNameContains byNameContains -> toJpa(byNameContains);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByOrganizerIn byOrganizerIn -> toJpa(byOrganizerIn);
        case ByLocked byLocked -> toJpa(byLocked);
        case ByDiscoverable byDiscoverable -> toJpa(byDiscoverable);
        case ByMemberOfSpace byMemberOfSpace -> toJpa(byMemberOfSpace);
        case BySpaceMatchesTextSearch bySearchQuery -> toJpa(bySearchQuery);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull BySpaceIdIn s) {
    return (space, cq, cb) -> space.get(Space_.spaceId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByName s) {
    return (space, cq, cb) -> cb.equal(space.get(Space_.name), s.value());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByNameContains s) {
    return (space, cq, cb) -> {
      final Expression<String> spaceName =
          cb.lower(space.get(Space_.name).get(SpaceName_.nameText));

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(spaceName, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByCreatedBefore s) {
    return (space, cq, cb) -> cb.lessThan(space.get(Space_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (space, cq, cb) -> cb.greaterThanOrEqualTo(space.get(Space_.createdAt), s.instant());
  }

  @Nonnull
  JpaSpecification<Space> toJpa(@Nonnull ByOrganizerIn s) {
    return (space, cq, cb) -> space.join(Space_.organizer).get(SpaceMember_.userId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByLocked s) {
    return (space, cq, cb) -> cb.equal(space.get(Space_.locked), s.value());
  }

  private @Nonnull JpaSpecification<Space> toJpa(@Nonnull ByDiscoverable s) {
    return (space, cq, cb) -> cb.equal(space.get(Space_.discoverable), s.value());
  }

  @Nonnull
  JpaSpecification<Space> toJpa(@Nonnull ByMemberOfSpace s) {
    return (space, cq, cb) -> {
      final Subquery<Space> sq = cq.subquery(Space.class);
      final Root<SpaceMember> spaceMember = sq.from(SpaceMember.class);

      final Join<SpaceMember, Space> spaces = spaceMember.join(SpaceMember_.space);
      return space.in(
          sq.select(spaces).where(cb.equal(spaceMember.get(SpaceMember_.userId), s.userId())));
    };
  }

  @Nonnull
  JpaSpecification<Space> toJpa(@Nonnull BySpaceMatchesTextSearch s) {
    return (space, cq, cb) ->
        jpaUtils.getTextSearchPredicate(space.get(Space_.searchVector), s.value(), cb);
  }
}
