/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment;

import jakarta.annotation.Nonnull;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface ResourceCommentSpecification extends LeafSpecification<ResourceComment> {

  static @Nonnull ByIdIn commentIdIs(@Nonnull ResourceCommentIdExt commentId) {
    return new ByIdIn(Set.of(commentId));
  }

  static @Nonnull ByIdIn commentIdIsIn(@Nonnull Set<ResourceCommentIdExt> commentIds) {
    return new ByIdIn(commentIds);
  }

  static @Nonnull ByTombstoned commentIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByCreatorUserIdIn commentIsCreatedBy(@Nonnull UserIdExt userId) {
    return new ByCreatorUserIdIn(Set.of(userId));
  }

  static @Nonnull ByResource resourceOfCommentHasId(@Nonnull ResourceIdExt resourceId) {
    return new ByResource(ResourceSpecification.resourceIdIs(resourceId));
  }

  static @Nonnull ByAssignment commentPublishedStatusIs(boolean value) {
    return new ByAssignment(AssignmentSpecification.assignmentPublishedStatusIs(value));
  }

  static @Nonnull ByAssignment commentIsPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsPublished());
  }

  static @Nonnull ByAssignment commentIsNotPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsNotPublished());
  }

  static @Nonnull ByAssignment userIsCandidateOfTheAssignmentOfTheComment(
      @Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAssignedCandidate(userId));
  }

  static @Nonnull ByAssignment userIsAdvisorOfTheAssignmentOfTheComment(@Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAdvising(userId));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheComment(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  record ByIdIn(@Nonnull Set<ResourceCommentIdExt> ids) implements ResourceCommentSpecification {}

  record ByTombstoned(boolean value) implements ResourceCommentSpecification {}

  record ByCreator(@Nonnull Specification<SpaceMember> creatorSpecification)
      implements ResourceCommentSpecification {}

  record ByCreatorUserIdIn(@Nonnull Set<UserIdExt> userIds)
      implements ResourceCommentSpecification {}

  record ByResource(@Nonnull Specification<Resource> resourceSpecification)
      implements ResourceCommentSpecification {}

  record ByAssignment(@Nonnull Specification<Assignment> assignmentSpecification)
      implements ResourceCommentSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements ResourceCommentSpecification {}
}
