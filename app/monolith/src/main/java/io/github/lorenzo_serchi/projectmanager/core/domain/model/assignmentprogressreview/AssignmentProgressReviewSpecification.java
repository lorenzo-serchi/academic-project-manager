/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface AssignmentProgressReviewSpecification
    extends LeafSpecification<AssignmentProgressReview> {

  static @Nonnull ByIdIn progressReviewIdIs(@Nonnull AssignmentProgressReviewIdExt id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByCreatedAfterOrAt progressReviewIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore progressReviewIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByAssignment assignmentOfTheProgressReviewIsNotPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsNotPublished());
  }

  static @Nonnull ByAssignment userIsCandidateOfTheAssignmentOfTheProgressReview(
      @Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAssignedCandidate(userId));
  }

  static @Nonnull ByAssignment userIsAdvisorOfTheAssignmentOfTheProgressReview(
      @Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAdvising(userId));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheProgressReview(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheProgressReview(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  record ByIdIn(@Nonnull Set<AssignmentProgressReviewIdExt> ids)
      implements AssignmentProgressReviewSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant)
      implements AssignmentProgressReviewSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant)
      implements AssignmentProgressReviewSpecification {}

  record ByAssignment(@Nonnull Specification<Assignment> assignmentSpecification)
      implements AssignmentProgressReviewSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements AssignmentProgressReviewSpecification {}
}
