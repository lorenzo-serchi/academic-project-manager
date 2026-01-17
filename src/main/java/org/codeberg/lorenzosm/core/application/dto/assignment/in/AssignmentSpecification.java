/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.assignment.in;

import jakarta.annotation.Nonnull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface AssignmentSpecification extends LeafSpecification<Assignment> {

  static @Nonnull BySpaceIdIn spaceOfAssignmentHasIdIn(@Nonnull Set<SpaceId> spaceIds) {
    return new BySpaceIdIn(spaceIds);
  }

  static @Nonnull ByAssignmentIdIn assignmentIdIs(@Nonnull AssignmentId id) {
    return new ByAssignmentIdIn(Set.of(id));
  }

  static @Nonnull ByAssignmentIdIn assignmentIdIsIn(@Nonnull Set<AssignmentId> ids) {
    return new ByAssignmentIdIn(ids);
  }

  static @Nonnull ByAdvisorIn userIsAdvising(@Nonnull UserId userId) {
    return new ByAdvisorIn(Set.of(userId));
  }

  static @Nonnull ByAdvisorIn usersAreAdvising(@Nonnull Set<UserId> userIds) {
    return new ByAdvisorIn(userIds);
  }

  static @Nonnull ByPublished assignmentPublishedStatusIs(boolean value) {
    return new ByPublished(value);
  }

  static @Nonnull ByPublished assignmentIsPublished() {
    return new ByPublished(true);
  }

  static @Nonnull ByPublished assignmentIsNotPublished() {
    return new ByPublished(false);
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

  static @Nonnull ByTaskLabelIn assignmentTaskHasLabels(@Nonnull Set<LabelId> labelIds) {
    return new ByTaskLabelIn(labelIds);
  }

  static @Nonnull ByAssignedCandidateIn userIsAssignedCandidate(@Nonnull UserId userId) {
    return new ByAssignedCandidateIn(Set.of(userId));
  }

  static @Nonnull ByAssignedCandidateIn usersAreAssignedCandidates(@Nonnull Set<UserId> userIds) {
    return new ByAssignedCandidateIn(userIds);
  }

  static @Nonnull BySpaceWhereUserIsOrganizer userIsOrganizerOfSpaceOfAssignment(
      @Nonnull UserId userId) {
    return new BySpaceWhereUserIsOrganizer(userId);
  }

  static @Nonnull BySpaceWhereUserIsMember userIsMemberOfSpaceOfAssignment(@Nonnull UserId userId) {
    return new BySpaceWhereUserIsMember(userId);
  }

  record BySpaceIdIn(@Nonnull Set<SpaceId> spaceIds) implements AssignmentSpecification {}

  record ByAssignmentIdIn(@Nonnull Set<AssignmentId> ids) implements AssignmentSpecification {}

  record ByAdvisorIn(@Nonnull Set<UserId> userIds) implements AssignmentSpecification {}

  record ByPublished(boolean value) implements AssignmentSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements AssignmentSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements AssignmentSpecification {}

  record ByLastActiveAfterOrAt(@Nonnull Instant instant) implements AssignmentSpecification {}

  record ByLastActiveBefore(@Nonnull Instant instant) implements AssignmentSpecification {}

  record ByScoreGreaterThanOrEqualTo(@Nonnull BigDecimal value)
      implements AssignmentSpecification {}

  record ByScoreLessThan(@Nonnull BigDecimal value) implements AssignmentSpecification {}

  record ByHonors(boolean value) implements AssignmentSpecification {}

  record ByTaskLabelIn(@Nonnull Set<LabelId> labelIds) implements AssignmentSpecification {}

  record ByAssignedCandidateIn(@Nonnull Set<UserId> userIds) implements AssignmentSpecification {}

  record BySpaceWhereUserIsOrganizer(@Nonnull UserId userId) implements AssignmentSpecification {}

  record BySpaceWhereUserIsMember(@Nonnull UserId userId) implements AssignmentSpecification {}
}
