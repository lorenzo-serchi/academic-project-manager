/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.task.in;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface TaskSpecification extends LeafSpecification<Task> {

  static @Nonnull ByTaskMatchesTextSearch taskMatchesTextSearchQuery(
      @Nonnull String textSearchQuery) {
    return new ByTaskMatchesTextSearch(textSearchQuery);
  }

  static BySpaceIdIn spaceOfTaskHasIdIn(@Nonnull Set<SpaceId> spaceIds) {
    return new BySpaceIdIn(spaceIds);
  }

  static ByTaskIdIn taskIdIs(@Nonnull TaskId taskId) {
    return new ByTaskIdIn(Set.of(taskId));
  }

  static ByTaskIdIn taskIdIsIn(@Nonnull Set<TaskId> taskIds) {
    return new ByTaskIdIn(taskIds);
  }

  static ByTitleContains taskTitleContains(@Nonnull String substring) {
    return new ByTitleContains(substring);
  }

  static ByDrafted taskDraftedStatusIs(boolean value) {
    return new ByDrafted(value);
  }

  static ByDrafted taskIsDrafted() {
    return new ByDrafted(true);
  }

  static ByDrafted taskIsNotDrafted() {
    return new ByDrafted(false);
  }

  static ByAssigned taskAssignedStatusIs(boolean value) {
    return new ByAssigned(value);
  }

  static ByAssigned taskIsAssigned() {
    return new ByAssigned(true);
  }

  static ByAssigned taskIsNotAssigned() {
    return new ByAssigned(false);
  }

  static ByArchived taskArchivedStatusIs(boolean value) {
    return new ByArchived(value);
  }

  static ByArchived taskIsArchived() {
    return new ByArchived(true);
  }

  static ByArchived taskIsNotArchived() {
    return new ByArchived(false);
  }

  static ByPublished taskPublishedStatusIs(boolean value) {
    return new ByPublished(value);
  }

  static ByPublished taskIsPublished() {
    return new ByPublished(true);
  }

  static ByPublished taskIsNotPublished() {
    return new ByPublished(false);
  }

  static ByLabelIn labelIdIn(@Nonnull Set<LabelId> labelIds) {
    return new ByLabelIn(labelIds);
  }

  /** The task must be assigned and have an advisor identified by the given {@code userId}. */
  static ByAdvisorIn userIsAdvisor(@Nonnull UserId userId) {
    return new ByAdvisorIn(Set.of(userId));
  }

  /** The task must be assigned and have advisors identified by the given {@code userIds}. */
  static ByAdvisorIn usersAreAdvisors(@Nonnull Set<UserId> userIds) {
    return new ByAdvisorIn(userIds);
  }

  /** The task must be assigned to the candidate identified by the given {@code userId}. */
  static ByAssignedCandidateIn userIsAssignedCandidate(@Nonnull UserId userId) {
    return new ByAssignedCandidateIn(Set.of(userId));
  }

  /** The task must be assigned to candidates identified by the given {@code userIds}. */
  static ByAssignedCandidateIn usersAreAssignedCandidates(@Nonnull Set<UserId> userIds) {
    return new ByAssignedCandidateIn(userIds);
  }

  /** The task must be created by the user identified by {@code userId}. */
  static ByCreator userIsCreator(@Nonnull UserId userId) {
    return new ByCreator(userId);
  }

  /**
   * The task must belong to a space where the user identified by {@code userId} is the organizer.
   */
  static BySpaceWhereUserIsOrganizer userIsOrganizerOfSpaceOfTask(@Nonnull UserId userId) {
    return new BySpaceWhereUserIsOrganizer(userId);
  }

  /** The task must belong to a space where the user identified by {@code userId} is a member. */
  static BySpaceWhereUserIsMember userIsMemberOfSpaceOfTask(@Nonnull UserId userId) {
    return new BySpaceWhereUserIsMember(userId);
  }

  record ByTaskMatchesTextSearch(@Nonnull String value) implements TaskSpecification {}

  record BySpaceIdIn(@Nonnull Set<SpaceId> spaceIds) implements TaskSpecification {}

  record ByTaskIdIn(@Nonnull Set<TaskId> ids) implements TaskSpecification {}

  record ByTitleContains(@Nonnull String substring) implements TaskSpecification {}

  record ByDrafted(boolean value) implements TaskSpecification {}

  record ByAssigned(boolean value) implements TaskSpecification {}

  record ByArchived(boolean value) implements TaskSpecification {}

  record ByPublished(boolean value) implements TaskSpecification {}

  record ByLabelIn(@Nonnull Set<LabelId> labelIds) implements TaskSpecification {}

  record ByAdvisorIn(@Nonnull Set<UserId> userIds) implements TaskSpecification {}

  record ByAssignedCandidateIn(@Nonnull Set<UserId> userIds) implements TaskSpecification {}

  record ByCreator(@Nonnull UserId userId) implements TaskSpecification {}

  record BySpaceWhereUserIsOrganizer(@Nonnull UserId userId) implements TaskSpecification {}

  record BySpaceWhereUserIsMember(@Nonnull UserId userId) implements TaskSpecification {}
}
