/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface TeamSpecification extends LeafSpecification<Team> {

  static @Nonnull ByIdIn teamIdIs(@Nonnull TeamIdExt teamId) {
    return new ByIdIn(Set.of(teamId));
  }

  static @Nonnull ByIdIn teamIdIsIn(@Nonnull Set<TeamIdExt> teamIds) {
    return new ByIdIn(teamIds);
  }

  static @Nonnull ByDbIdIn teamIs(@Nonnull Team team) {
    return new ByDbIdIn(Set.of(team.getIdNonNull()));
  }

  static @Nonnull ByDbIdIn teamDbIdIsIn(@Nonnull Set<Long> teamDbIds) {
    return new ByDbIdIn(Set.copyOf(teamDbIds));
  }

  static @Nonnull ByTombstoned teamIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByDiscoverable teamIsDiscoverable() {
    return new ByDiscoverable(true);
  }

  static @Nonnull ByDiscoverable teamIsNotDiscoverable() {
    return new ByDiscoverable(false);
  }

  static @Nonnull ByCreatedAfterOrAt teamIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore teamIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByStatusIsIn teamIsNotAssigned() {
    return new ByStatusIsIn(TeamStatus.getUnassignedStates());
  }

  static @Nonnull ByStatusIsIn teamIsAssigned() {
    return new ByStatusIsIn(TeamStatus.getAssignedStates());
  }

  static @Nonnull ByStatusIsIn teamIsVerified() {
    return new ByStatusIsIn(TeamStatus.getVerifiedStates());
  }

  static @Nonnull ByStatusIsIn teamVerifiedStatusIs(boolean verified) {
    return new ByStatusIsIn(
        verified ? TeamStatus.getVerifiedStates() : TeamStatus.getUnverifiedStates());
  }

  static @Nonnull ByTeamMember teamMemberFullNameContains(@Nonnull String substring) {
    return new ByTeamMember(TeamMemberSpecification.teamMemberFullNameContains(substring));
  }

  static @Nonnull ByTeamMember userIsTeamMember(@Nonnull UserIdExt userId) {
    return new ByTeamMember(TeamMemberSpecification.teamMemberUserIdIs(userId));
  }

  static @Nonnull ByTeamLeaderUserIdIs teamLeaderIsTheSpaceMember(
      @Nonnull SpaceMember spaceMember) {
    return new ByTeamLeaderUserIdIs(spaceMember.getUserId());
  }

  static @Nonnull ByTeamLeaderUserIdIs userIsLeaderOfTheTeam(@Nonnull UserIdExt userId) {
    return new ByTeamLeaderUserIdIs(userId);
  }

  static @Nonnull ByAssignment teamIsAssignedToAssignmentWithId(
      @Nonnull AssignmentIdExt assignmentId) {
    return new ByAssignment(AssignmentSpecification.assignmentIdIs(assignmentId));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheTeam(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheTeam(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  static @Nonnull BySpace spaceOfTheTeamHasIdIn(@Nonnull Set<SpaceIdExt> spaceIds) {
    return new BySpace(SpaceSpecification.spaceIdIsIn(spaceIds));
  }

  static @Nonnull BySpaceDbIdIsIn spaceOfTheTeamIs(@Nonnull Space space) {
    return new BySpaceDbIdIsIn(Set.of(space.getIdNonNull()));
  }

  record ByIdIn(@Nonnull Set<TeamIdExt> teamIds) implements TeamSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> teamDbIds) implements TeamSpecification {}

  record ByTombstoned(boolean value) implements TeamSpecification {}

  record ByDiscoverable(boolean value) implements TeamSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements TeamSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements TeamSpecification {}

  record ByStatusIsIn(@Nonnull Set<TeamStatus> states) implements TeamSpecification {}

  record ByTeamMember(@Nonnull Specification<TeamMember> teamMemberSpecification)
      implements TeamSpecification {}

  record ByTeamLeaderUserIdIs(@Nonnull UserIdExt userId) implements TeamSpecification {}

  record ByAssignment(@Nonnull Specification<Assignment> assignmentSpecification)
      implements TeamSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification) implements TeamSpecification {}

  record BySpaceDbIdIsIn(@Nonnull Set<Long> spaceDbIds) implements TeamSpecification {}
}
