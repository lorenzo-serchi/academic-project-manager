/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification;

public sealed interface TeamMemberSpecification extends LeafSpecification<TeamMember> {

  static @Nonnull ByIdIn teamMemberIdIs(@Nonnull TeamMemberIdExt id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByDbIdIn teamMemberIs(@Nonnull TeamMember teamMember) {
    return new ByDbIdIn(Set.of(teamMember.getIdNonNull()));
  }

  static @Nonnull ByTombstoned teamMemberIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByJoinedAfterOrAt teamMemberJoinedAfterOrAt(@Nonnull Instant instant) {
    return new ByJoinedAfterOrAt(instant);
  }

  static @Nonnull ByJoinedBefore teamMemberJoinedBefore(@Nonnull Instant instant) {
    return new ByJoinedBefore(instant);
  }

  static @Nonnull ByLeader userIsTeamLeader() {
    return new ByLeader(true);
  }

  static @Nonnull ByTeam userIsLeaderOfTheTeamOfTheTeamMember(@Nonnull UserIdExt userId) {
    return new ByTeam(TeamSpecification.userIsLeaderOfTheTeam(userId));
  }

  static @Nonnull ByTeam userIsMemberOfTheTeamOfTheTeamMember(@Nonnull UserIdExt userId) {
    return new ByTeam(TeamSpecification.userIsTeamMember(userId));
  }

  static @Nonnull ByTeam teamOfTheTeamMemberIsHidden() {
    return new ByTeam(TeamSpecification.teamIsNotDiscoverable());
  }

  static @Nonnull ByTeam teamOfTheTeamMemberHasIdIn(@Nonnull Set<TeamIdExt> teamIds) {
    return new ByTeam(TeamSpecification.teamIdIsIn(teamIds));
  }

  static @Nonnull ByTeam teamOfTheTeamMemberHasId(@Nonnull TeamIdExt teamId) {
    return new ByTeam(TeamSpecification.teamIdIs(teamId));
  }

  static @Nonnull ByTeamDbIdIsIn teamOfTheTeamMemberIs(@Nonnull Team team) {
    return new ByTeamDbIdIsIn(Set.of(team.getIdNonNull()));
  }

  static @Nonnull ByAssignment userIsAdvisorToAssignmentOfTheTeam(@Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAdvising(userId));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheTeamMember(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheTeamMember(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  static @Nonnull BySpaceMember teamMemberIsTheSpaceMember(@Nonnull SpaceMember spaceMember) {
    // FIXME [performance] this results in a subquery, when the db identifier of the space member
    //  can be accessed directly on the Team Member (fk)
    return new BySpaceMember(SpaceMemberSpecification.spaceMemberIs(spaceMember));
  }

  static @Nonnull ByUser teamMemberFullNameContains(@Nonnull String substring) {
    return new ByUser(UserSpecification.userFullNameContains(substring));
  }

  static @Nonnull ByUserIdIn teamMemberUserIdIs(@Nonnull UserIdExt userId) {
    return new ByUserIdIn(Set.of(userId));
  }

  record ByIdIn(@Nonnull Set<TeamMemberIdExt> ids) implements TeamMemberSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> spaceMemberDbIds) implements TeamMemberSpecification {}

  record ByTombstoned(boolean value) implements TeamMemberSpecification {}

  record ByJoinedAfterOrAt(@Nonnull Instant instant) implements TeamMemberSpecification {}

  record ByJoinedBefore(@Nonnull Instant instant) implements TeamMemberSpecification {}

  record ByLeader(boolean value) implements TeamMemberSpecification {}

  record ByTeam(@Nonnull Specification<Team> teamSpecification)
      implements TeamMemberSpecification {}

  record ByTeamDbIdIsIn(@Nonnull Set<Long> teamDbIds) implements TeamMemberSpecification {}

  record ByAssignment(@Nonnull Specification<Assignment> assignmentSpecification)
      implements TeamMemberSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements TeamMemberSpecification {}

  record BySpaceMember(@Nonnull Specification<SpaceMember> spaceMemberSpecification)
      implements TeamMemberSpecification {}

  record ByUser(@Nonnull Specification<User> userSpecification)
      implements TeamMemberSpecification {}

  record ByUserIdIn(@Nonnull Set<UserIdExt> userIds) implements TeamMemberSpecification {}
}
