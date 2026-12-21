/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment;

import jakarta.annotation.Nonnull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface AssignmentSpecification extends LeafSpecification<Assignment> {

  static @Nonnull ByIdIn assignmentIdIs(@Nonnull AssignmentIdExt id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByIdIn assignmentIdIsIn(@Nonnull Set<AssignmentIdExt> ids) {
    return new ByIdIn(ids);
  }

  static @Nonnull ByDbIdIn assignmentIs(@Nonnull Assignment assignment) {
    return new ByDbIdIn(Set.of(assignment.getIdNonNull()));
  }

  static @Nonnull ByDbIdIn assignmentDbIdIs(long assignmentDbId) {
    return new ByDbIdIn(Set.of(assignmentDbId));
  }

  static @Nonnull ByDbIdIn assignmentDbIdIsIn(@Nonnull Set<Long> assignmentDbIds) {
    return new ByDbIdIn(Set.copyOf(assignmentDbIds));
  }

  static @Nonnull ByTombstoned assignmentIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByStatusIn assignmentActiveStatusIs(boolean value) {
    return new ByStatusIn(
        value ? AssignmentStatus.getActiveStates() : AssignmentStatus.getArchivedStates());
  }

  static @Nonnull ByStatusIn assignmentArchivedStatusIs(boolean value) {
    return new ByStatusIn(
        value ? AssignmentStatus.getArchivedStates() : AssignmentStatus.getActiveStates());
  }

  static @Nonnull ByStatusIn assignmentIsActive() {
    return new ByStatusIn(AssignmentStatus.getActiveStates());
  }

  static @Nonnull ByStatusIn assignmentIsArchived() {
    return new ByStatusIn(AssignmentStatus.getArchivedStates());
  }

  static @Nonnull ByStatusIn assignmentPublishedStatusIs(boolean value) {
    return new ByStatusIn(
        value ? AssignmentStatus.getPublishedStates() : AssignmentStatus.getNotPublishedStates());
  }

  static @Nonnull ByStatusIn assignmentIsPublished() {
    return new ByStatusIn(AssignmentStatus.getPublishedStates());
  }

  static @Nonnull ByStatusIn assignmentIsNotPublished() {
    return new ByStatusIn(AssignmentStatus.getNotPublishedStates());
  }

  static @Nonnull ByCreatedAfterOrAt assignmentIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore assignmentIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByLastActiveAfterOrAt assignmentIsLastActiveAfterOrAt(@Nonnull Instant instant) {
    return new ByLastActiveAfterOrAt(instant);
  }

  static @Nonnull ByLastActiveBefore assignmentIsLastActiveBefore(@Nonnull Instant instant) {
    return new ByLastActiveBefore(instant);
  }

  static @Nonnull ByScoreGreaterThanOrEqualTo assignmentScoreIsGreaterThanOrEqualTo(
      @Nonnull BigDecimal value) {
    return new ByScoreGreaterThanOrEqualTo(value);
  }

  static @Nonnull ByScoreLessThan assignmentScoreIsLessThan(@Nonnull BigDecimal value) {
    return new ByScoreLessThan(value);
  }

  static @Nonnull ByHonors assignmentHasHonorsStatus(boolean value) {
    return new ByHonors(value);
  }

  static @Nonnull ByAdvisor userIsAdvising(@Nonnull UserIdExt userId) {
    return new ByAdvisor(SpaceMemberSpecification.spaceMemberUserIdIs(userId));
  }

  static @Nonnull ByAdvisor usersAreAdvising(@Nonnull Set<UserIdExt> userIds) {
    return new ByAdvisor(SpaceMemberSpecification.spaceMemberUserIdIsIn(userIds));
  }

  static @Nonnull ByAssignedCandidate userIsAssignedCandidate(@Nonnull UserIdExt userId) {
    return new ByAssignedCandidate(SpaceMemberSpecification.spaceMemberUserIdIs(userId));
  }

  static @Nonnull ByAssignedCandidate usersAreAssignedCandidates(@Nonnull Set<UserIdExt> userIds) {
    return new ByAssignedCandidate(SpaceMemberSpecification.spaceMemberUserIdIsIn(userIds));
  }

  static @Nonnull ByTeamDbIdIn assignmentTeamIs(@Nonnull Team team) {
    return new ByTeamDbIdIn(Set.of(team.getIdNonNull()));
  }

  static @Nonnull ByAssignedTaskLabel assignmentTaskHasLabels(@Nonnull Set<LabelIdExt> labelIds) {
    return new ByAssignedTaskLabel(LabelSpecification.labelIdIsIn(labelIds));
  }

  static @Nonnull BySpace userIsTheOrganizerOfTheSpaceOfTheAssignment(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsMemberOfSpaceOfAssignment(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  static @Nonnull BySpace spaceOfAssignmentHasIdIn(@Nonnull Set<SpaceIdExt> spaceIds) {
    return new BySpace(SpaceSpecification.spaceIdIsIn(spaceIds));
  }

  record ByIdIn(@Nonnull Set<AssignmentIdExt> ids) implements AssignmentSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> assignmentDbIds) implements AssignmentSpecification {}

  record ByTombstoned(boolean value) implements AssignmentSpecification {}

  record ByStatusIn(@Nonnull Set<AssignmentStatus> states) implements AssignmentSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements AssignmentSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements AssignmentSpecification {}

  record ByLastActiveAfterOrAt(@Nonnull Instant instant) implements AssignmentSpecification {}

  record ByLastActiveBefore(@Nonnull Instant instant) implements AssignmentSpecification {}

  record ByScoreGreaterThanOrEqualTo(@Nonnull BigDecimal value)
      implements AssignmentSpecification {}

  record ByScoreLessThan(@Nonnull BigDecimal value) implements AssignmentSpecification {}

  record ByHonors(boolean value) implements AssignmentSpecification {}

  record ByAdvisor(@Nonnull Specification<SpaceMember> advisorSpecification)
      implements AssignmentSpecification {}

  record ByAssignedCandidate(@Nonnull Specification<SpaceMember> candidateSpecification)
      implements AssignmentSpecification {}

  record ByTeam(@Nonnull Specification<Team> teamSpecification)
      implements AssignmentSpecification {}

  record ByTeamDbIdIn(@Nonnull Set<Long> teamDbIds) implements AssignmentSpecification {}

  record ByAssignedTaskLabel(@Nonnull Specification<Label> labelSpecification)
      implements AssignmentSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements AssignmentSpecification {}
}
