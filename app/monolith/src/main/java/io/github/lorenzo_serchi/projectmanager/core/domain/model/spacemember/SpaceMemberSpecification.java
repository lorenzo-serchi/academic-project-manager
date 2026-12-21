/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification;

public sealed interface SpaceMemberSpecification extends LeafSpecification<SpaceMember> {

  static @Nonnull ByIdIn spaceMemberIdIs(@Nonnull SpaceMemberIdExt id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByIdIn spaceMemberIdIsIn(@Nonnull Set<SpaceMemberIdExt> ids) {
    return new ByIdIn(Set.copyOf(ids));
  }

  static @Nonnull ByDbIdIn spaceMemberIs(@Nonnull SpaceMember spaceMember) {
    return new ByDbIdIn(Set.of(spaceMember.getIdNonNull()));
  }

  static @Nonnull ByRole spaceMemberRoleIs(@Nonnull SpaceRole role) {
    return new ByRole(role);
  }

  static @Nonnull ByAvailableActiveAdvisoriesGreaterThanOrEqualTo
      spaceMemberAvailableActiveAdvisoriesIsGreaterThanOrEqualTo(int count) {
    return new ByAvailableActiveAdvisoriesGreaterThanOrEqualTo(count);
  }

  static @Nonnull ByJoinedBefore spaceMemberJoinedBefore(@Nonnull Instant instant) {
    return new ByJoinedBefore(instant);
  }

  static @Nonnull ByJoinedAfterOrAt spaceMemberJoinedAfterOrAt(@Nonnull Instant instant) {
    return new ByJoinedAfterOrAt(instant);
  }

  static @Nonnull ByLeft spaceMemberLeaveStatusIs(boolean leaveStatus) {
    return new ByLeft(leaveStatus);
  }

  static @Nonnull ByLeft spaceMemberHasLeftTheSpace() {
    return new ByLeft(true);
  }

  static @Nonnull ByLeft spaceMemberHasNotLeftTheSpace() {
    return new ByLeft(false);
  }

  static @Nonnull ByAdvisorToAssignment spaceMemberIsAdvisorToAssignment(
      @Nonnull Assignment assignment) {
    return new ByAdvisorToAssignment(AssignmentSpecification.assignmentIs(assignment));
  }

  static @Nonnull ByAdvisorToAssignment spaceMemberIsAdvisorToAssignmentWithDbIdIn(
      @Nonnull Set<Long> assignmentDbIds) {
    return new ByAdvisorToAssignment(AssignmentSpecification.assignmentDbIdIsIn(assignmentDbIds));
  }

  static @Nonnull ByTeamMember spaceMemberIsMemberOfTheTeam(@Nonnull Team team) {
    return new ByTeamMember(TeamMemberSpecification.teamOfTheTeamMemberIs(team));
  }

  static @Nonnull ByTeamMember spaceMemberIsLeaderOfTheTeam(@Nonnull Team team) {
    return new ByTeamMember(
        Specification.bothHold(
            TeamMemberSpecification.userIsTeamLeader(),
            TeamMemberSpecification.teamOfTheTeamMemberIs(team)));
  }

  static @Nonnull ByTeamMember spaceMemberIsLeaderOfTheTeam(@Nonnull TeamIdExt teamId) {
    return new ByTeamMember(
        Specification.bothHold(
            TeamMemberSpecification.userIsTeamLeader(),
            TeamMemberSpecification.teamOfTheTeamMemberHasId(teamId)));
  }

  static @Nonnull ByUser spaceMemberFullNameContains(@Nonnull String substring) {
    return new ByUser(UserSpecification.userFullNameContains(substring));
  }

  static @Nonnull ByUserIdIn spaceMemberUserIs(@Nonnull User user) {
    return new ByUserIdIn(Set.of(user.getUserId()));
  }

  static @Nonnull ByUserIdIn spaceMemberUserIdIs(@Nonnull UserIdExt id) {
    return new ByUserIdIn(Set.of(id));
  }

  static @Nonnull ByUserIdIn spaceMemberUserIdIsIn(@Nonnull Set<UserIdExt> ids) {
    return new ByUserIdIn(ids);
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheSpaceMember(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheSpaceMember(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  static @Nonnull BySpace spaceOfTheSpaceMemberIs(@Nonnull Space space) {
    // FIXME [performance] this results in a subquery, when the db identifier of the space can be
    //  accessed directly on the Space Member (fk)
    return new BySpace(SpaceSpecification.spaceDbIdIs(space.getIdNonNull()));
  }

  static @Nonnull BySpace spaceOfTheSpaceMemberIs(
      @Nonnull Specification<Space> spaceSpecification) {
    return new BySpace(spaceSpecification);
  }

  static @Nonnull BySpace spaceOfTheSpaceMemberHasId(@Nonnull SpaceIdExt spaceId) {
    return new BySpace(SpaceSpecification.spaceIdIs(spaceId));
  }

  static @Nonnull BySpace spaceOfTheSpaceMemberHasIdIn(@Nonnull Set<SpaceIdExt> spaceIds) {
    return new BySpace(SpaceSpecification.spaceIdIsIn(spaceIds));
  }

  static @Nonnull BySpaceDbIdIn spaceOfTheSpaceMemberHasDbIdIn(@Nonnull Set<Long> spaceDbIds) {
    return new BySpaceDbIdIn(Set.copyOf(spaceDbIds));
  }

  record ByIdIn(@Nonnull Set<SpaceMemberIdExt> ids) implements SpaceMemberSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> spaceMembersDbIds) implements SpaceMemberSpecification {}

  record ByRole(@Nonnull SpaceRole role) implements SpaceMemberSpecification {}

  record ByAvailableActiveAdvisoriesGreaterThanOrEqualTo(int count)
      implements SpaceMemberSpecification {}

  record ByJoinedBefore(@Nonnull Instant instant) implements SpaceMemberSpecification {}

  record ByJoinedAfterOrAt(@Nonnull Instant instant) implements SpaceMemberSpecification {}

  record ByLeft(boolean value) implements SpaceMemberSpecification {}

  record ByAdvisorToAssignment(@Nonnull Specification<Assignment> assignmentSpecification)
      implements SpaceMemberSpecification {}

  record ByTeamMember(@Nonnull Specification<TeamMember> teamMemberSpecification)
      implements SpaceMemberSpecification {}

  record ByUser(@Nonnull Specification<User> userSpecification)
      implements SpaceMemberSpecification {}

  record ByUserIdIn(@Nonnull Set<UserIdExt> userIds) implements SpaceMemberSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements SpaceMemberSpecification {}

  record BySpaceDbIdIn(@Nonnull Set<Long> spaceDbIds) implements SpaceMemberSpecification {}
}
