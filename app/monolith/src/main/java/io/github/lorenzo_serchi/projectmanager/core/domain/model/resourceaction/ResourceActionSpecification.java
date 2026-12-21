/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction;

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

public sealed interface ResourceActionSpecification extends LeafSpecification<ResourceAction> {

  static @Nonnull ByIdIn actionIdIs(@Nonnull ResourceActionIdExt actionId) {
    return new ByIdIn(Set.of(actionId));
  }

  static @Nonnull ByTimestampAfterOrAt actionOccurredAfterOrAt(@Nonnull Instant instant) {
    return new ByTimestampAfterOrAt(instant);
  }

  static @Nonnull ByTypeIsIn actionTypeIsIn(@Nonnull Set<ResourceActionType> types) {
    return new ByTypeIsIn(types);
  }

  static @Nonnull ByAssignment resourceIsNotPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsNotPublished());
  }

  static @Nonnull ByAssignment userIsCandidateOfTheAssignmentOfTheResource(
      @Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAssignedCandidate(userId));
  }

  static @Nonnull ByAssignment userIsAdvisorOfTheAssignmentOfTheResource(
      @Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAdvising(userId));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheResource(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  record ByIdIn(@Nonnull Set<ResourceActionIdExt> ids) implements ResourceActionSpecification {}

  record ByTimestampAfterOrAt(@Nonnull Instant instant) implements ResourceActionSpecification {}

  record ByTypeIsIn(@Nonnull Set<ResourceActionType> types)
      implements ResourceActionSpecification {}

  record ByAssignment(@Nonnull Specification<Assignment> assignmentSpecification)
      implements ResourceActionSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements ResourceActionSpecification {}
}
