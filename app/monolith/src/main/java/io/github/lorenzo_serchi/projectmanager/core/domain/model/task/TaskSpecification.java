/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task;

import jakarta.annotation.Nonnull;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface TaskSpecification extends LeafSpecification<Task> {

  static @Nonnull ByIdIn taskIdIs(@Nonnull TaskIdExt taskId) {
    return new ByIdIn(Set.of(taskId));
  }

  static @Nonnull ByIdIn taskIdIsIn(@Nonnull Set<TaskIdExt> taskIds) {
    return new ByIdIn(taskIds);
  }

  static @Nonnull ByDbIdIn taskIs(@Nonnull Task task) {
    return new ByDbIdIn(Set.of(task.getIdNonNull()));
  }

  static @Nonnull ByDbIdIn taskDbIdIsIn(@Nonnull Set<Long> taskDbIds) {
    return new ByDbIdIn(Set.copyOf(taskDbIds));
  }

  static @Nonnull ByTombstoned taskIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByTextSearch taskMatchesTextSearchQuery(@Nonnull String textSearchQuery) {
    return new ByTextSearch(textSearchQuery);
  }

  static @Nonnull ByTitle taskTitleIs(@Nonnull TaskTitle value) {
    return new ByTitle(value);
  }

  static @Nonnull ByTitleContains taskTitleContains(@Nonnull String substring) {
    return new ByTitleContains(substring);
  }

  static @Nonnull ByStatusIsIn taskDraftedStatusIs(boolean drafted) {
    return new ByStatusIsIn(
        drafted ? TaskStatus.getDraftedStates() : TaskStatus.getUndraftedStates());
  }

  static @Nonnull ByStatusIsIn taskIsDrafted() {
    return new ByStatusIsIn(TaskStatus.getDraftedStates());
  }

  static @Nonnull ByStatusIsIn taskIsNotDrafted() {
    return new ByStatusIsIn(TaskStatus.getUndraftedStates());
  }

  static @Nonnull ByStatusIsIn taskAssignedStatusIs(boolean assigned) {
    return new ByStatusIsIn(
        assigned ? TaskStatus.getAssignedStates() : TaskStatus.getUnassignedStates());
  }

  static @Nonnull ByStatusIsIn taskIsAssigned() {
    return new ByStatusIsIn(TaskStatus.getAssignedStates());
  }

  static @Nonnull ByStatusIsIn taskIsNotAssigned() {
    return new ByStatusIsIn(TaskStatus.getUnassignedStates());
  }

  static @Nonnull ByRequested taskRequestedStatusIs(boolean value) {
    return new ByRequested(value);
  }

  static @Nonnull ByCreatorUserIdIn userIsCreatorOfTheTask(@Nonnull UserIdExt userId) {
    return new ByCreatorUserIdIn(Set.of(userId));
  }

  static @Nonnull ByAssignedLabel taskHasLabelInHierarchyOfLabelWithIdIn(
      @Nonnull Set<LabelIdExt> labelIds) {
    return new ByAssignedLabel(LabelSpecification.labelIdIsIn(labelIds));
  }

  static @Nonnull ByAssignment taskAssignmentIs(@Nonnull Assignment assignment) {
    return new ByAssignment(AssignmentSpecification.assignmentIs(assignment));
  }

  static @Nonnull ByAssignment taskArchivedStatusIs(boolean value) {
    return new ByAssignment(AssignmentSpecification.assignmentArchivedStatusIs(value));
  }

  static @Nonnull ByAssignment taskIsArchived() {
    return new ByAssignment(AssignmentSpecification.assignmentIsArchived());
  }

  static @Nonnull ByAssignment taskIsNotArchived() {
    return new ByAssignment(AssignmentSpecification.assignmentIsActive());
  }

  static @Nonnull ByAssignment taskPublishedStatusIs(boolean value) {
    return new ByAssignment(AssignmentSpecification.assignmentPublishedStatusIs(value));
  }

  static @Nonnull ByAssignment taskIsPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsPublished());
  }

  static @Nonnull ByAssignment taskIsNotPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsNotPublished());
  }

  static @Nonnull ByAssignment userIsAdvisorOfTheTask(@Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAdvising(userId));
  }

  static @Nonnull ByAssignment userIsAssignedCandidateOfTheTask(@Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAssignedCandidate(userId));
  }

  static @Nonnull BySpace spaceOfTaskHasIdIn(@Nonnull Set<SpaceIdExt> spaceIds) {
    return new BySpace(SpaceSpecification.spaceIdIsIn(spaceIds));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheTask(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheTask(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  record ByIdIn(@Nonnull Set<TaskIdExt> ids) implements TaskSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> taskDbIds) implements TaskSpecification {}

  record ByTombstoned(boolean value) implements TaskSpecification {}

  record ByTextSearch(@Nonnull String value) implements TaskSpecification {}

  record ByTitle(@Nonnull TaskTitle value) implements TaskSpecification {}

  record ByTitleContains(@Nonnull String substring) implements TaskSpecification {}

  record ByStatusIsIn(@Nonnull Set<TaskStatus> states) implements TaskSpecification {}

  record ByRequested(boolean value) implements TaskSpecification {}

  record ByCreator(@Nonnull Specification<SpaceMember> creatorSpecification)
      implements TaskSpecification {}

  record ByCreatorUserIdIn(@Nonnull Set<UserIdExt> userIds) implements TaskSpecification {}

  record ByAssignedLabel(@Nonnull Specification<Label> labelSpecification)
      implements TaskSpecification {}

  record ByAssignment(@Nonnull Specification<Assignment> assignmentSpecification)
      implements TaskSpecification {}

  record ByAssignmentDbIdIn(@Nonnull Set<Long> assignmentDbIds) implements TaskSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification) implements TaskSpecification {}

  record BySpaceDbIdIn(@Nonnull Set<Long> spaceDbIds) implements TaskSpecification {}
}
