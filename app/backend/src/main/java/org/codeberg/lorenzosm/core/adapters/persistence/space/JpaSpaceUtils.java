/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.space;

import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.userIsMemberOfTheSpace;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class JpaSpaceUtils {

  private final JpaSpaceSpecificationMapper spaceSpecificationMapper;

  public JpaSpaceUtils(@Nonnull JpaSpaceSpecificationMapper spaceSpecificationMapper) {
    this.spaceSpecificationMapper = spaceSpecificationMapper;
  }

  /** Returns a subquery to filter for spaces where the user is an organizer */
  public @Nonnull Subquery<Space> getSpacesWhereUserIsOrganizer(
      @Nonnull UserId userId, @Nonnull CriteriaQuery<?> cq, @Nonnull CriteriaBuilder cb) {
    final Subquery<Space> sq = cq.subquery(Space.class);
    final Root<Space> space = sq.from(Space.class);
    final Predicate userIsOrganizerOfSpace =
        spaceSpecificationMapper
            .toJpa(SpaceSpecification.spaceOrganizerHasUserId(userId))
            .toCriteriaPredicate(space, cq, cb);
    return sq.select(space).where(userIsOrganizerOfSpace);
  }

  /** Returns a subquery to filter for spaces where the user is a member. */
  public @Nonnull Subquery<Space> getSpacesWhereUserIsMember(
      @Nonnull UserId userId, @Nonnull CriteriaQuery<?> cq, @Nonnull CriteriaBuilder cb) {
    final Subquery<Space> sq = cq.subquery(Space.class);
    final Root<Space> space = sq.from(Space.class);
    final Predicate userIsMemberOfSpace =
        spaceSpecificationMapper
            .toJpa(userIsMemberOfTheSpace(userId))
            .toCriteriaPredicate(space, cq, cb);
    return sq.select(space).where(userIsMemberOfSpace);
  }
}
