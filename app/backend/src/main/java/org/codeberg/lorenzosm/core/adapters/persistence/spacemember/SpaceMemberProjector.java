/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Selection;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.adapters.persistence.user.UserProjector;
import org.codeberg.lorenzosm.core.application.services.spacemember.internal.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;

@Dependent
public class SpaceMemberProjector {

  private final UserProjector userProjector;

  public SpaceMemberProjector(@Nonnull UserProjector userProjector) {this.userProjector = userProjector;}

  @Nonnull
  public Selection<SpaceMemberEntityDto> project(
      @Nonnull From<?, SpaceMember> spaceMember, @Nonnull CriteriaBuilder cb) {
    return cb.construct(
        SpaceMemberEntityDto.class,
        spaceMember.get(AbstractBaseEntity_.id),
        spaceMember.get(SpaceMember_.spaceMemberId),
        spaceMember.join(SpaceMember_.space, JoinType.LEFT).get(Space_.spaceId),
        spaceMember.get(SpaceMember_.role),
        userProjector.project(
            spaceMember.join(SpaceMember_.user, JoinType.LEFT), cb),
        spaceMember.get(SpaceMember_.maxAdvisableTasks),
        spaceMember.get(SpaceMember_.activelyAdvisedTasksCount),
        spaceMember.get(SpaceMember_.joinedAt));
  }
}
