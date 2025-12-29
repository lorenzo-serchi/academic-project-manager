/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Path;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserUtils;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.ByAvailableAdvisableTasks;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.ByJoinedAfterOrAt;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.ByJoinedBefore;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.ByMemberFullNameContains;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.ByRole;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.BySpaceIdIn;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.BySpaceMemberIdIn;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.BySpaceWhereUserIsMember;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;

@Dependent
public class JpaSpaceMemberSpecificationMapper extends JpaBaseSpecificationMapper<SpaceMember> {

  private final JpaSpaceUtils spaceUtils;
  private final JpaUserUtils userUtils;

  public JpaSpaceMemberSpecificationMapper(
      @Nonnull JpaSpaceUtils spaceUtils,
      @Nonnull JpaUserUtils userUtils) {
    this.spaceUtils = spaceUtils;
    this.userUtils = userUtils;
  }

  @Override
  protected @Nonnull JpaSpecification<SpaceMember> toJpaSpecification(
      @Nonnull LeafSpecification<SpaceMember> spec) {
    if (spec instanceof SpaceMemberSpecification spaceMemberSpecification) {
      return switch (spaceMemberSpecification) {
        case ByMemberFullNameContains byMemberFullNameContains -> toJpa(byMemberFullNameContains);
        case BySpaceWhereUserIsMember bySpaceWhereUserIsMember -> toJpa(bySpaceWhereUserIsMember);
        case ByRole byRole -> toJpa(byRole);
        case BySpaceIdIn bySpaceIn -> toJpa(bySpaceIn);
        case ByAvailableAdvisableTasks byAvailableAdvisableTasks ->
            toJpa(byAvailableAdvisableTasks);
        case ByJoinedBefore byJoinedBefore -> toJpa(byJoinedBefore);
        case ByJoinedAfterOrAt byJoinedAfterOrAt -> toJpa(byJoinedAfterOrAt);
        case BySpaceMemberIdIn bySpaceMemberIdIn -> toJpa(bySpaceMemberIdIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByMemberFullNameContains s) {
    return (spaceMember, cq, cb) ->
        spaceMember.get(SpaceMember_.user)
            .in(userUtils.usersWhereFullNameContainsSubstring(s.substring(), cq, cb));
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull BySpaceWhereUserIsMember s) {
    return (spaceMember, cq, cb) ->
        spaceMember.get(SpaceMember_.space)
            .in(spaceUtils.getSpacesWhereUserIsMember(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByRole s) {
    return (spaceMember, cq, cb) ->
        cb.equal(spaceMember.get(SpaceMember_.role), s.role());
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull BySpaceIdIn s) {
    return (spaceMember, cq, cb) ->
        spaceMember
            .join(SpaceMember_.space)
            .get(Space_.spaceId)
            .in(s.spaceIds());
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByAvailableAdvisableTasks s) {
    return (spaceMember, cq, cb) -> {
      final Path<Integer> maxAdvisableTasks = spaceMember.get(SpaceMember_.maxAdvisableTasks);
      final Path<Integer> activelyAdvisedTasks =
          spaceMember.get(SpaceMember_.activelyAdvisedTasksCount);

      // TODO: [test] ensure this is false whenever either integer is NULL
      return cb.equal(cb.diff(maxAdvisableTasks, activelyAdvisedTasks), s.count());
    };
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByJoinedBefore s) {
    return (spaceMember, cq, cb) ->
        cb.lessThan(spaceMember.get(SpaceMember_.joinedAt), s.instant());
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByJoinedAfterOrAt s) {
    return (spaceMember, cq, cb) ->
        cb.greaterThanOrEqualTo(spaceMember.get(SpaceMember_.joinedAt), s.instant());
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull BySpaceMemberIdIn s) {
    return (spaceMember, cq, cb) ->
        spaceMember.get(SpaceMember_.spaceMemberId).in(s.ids());
  }
}
