/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface TopicSpecification extends LeafSpecification<Topic> {

  static @Nonnull ByIdIn topicIdIs(@Nonnull TopicIdExt id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByIdIn topicIdIsIn(@Nonnull Set<TopicIdExt> ids) {
    return new ByIdIn(ids);
  }

  static @Nonnull ByDbIdIn topicIs(@Nonnull Topic topic) {
    return new ByDbIdIn(Set.of(topic.getIdNonNull()));
  }

  static @Nonnull ByDbIdIn topicDbIdIsIn(@Nonnull Set<Long> topicDbIds) {
    return new ByDbIdIn(Set.copyOf(topicDbIds));
  }

  static @Nonnull ByTombstoned topicIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByTextSearch topicMatchesTextSearchQuery(@Nonnull String textSearchQuery) {
    return new ByTextSearch(textSearchQuery);
  }

  static @Nonnull ByUrgencyGreaterThanOrEqualTo topicHasUrgencyGreaterThanOrEqualTo(
      @Nonnull TopicUrgency value) {
    return new ByUrgencyGreaterThanOrEqualTo(value);
  }

  static @Nonnull ByUrgencyLessThan topicHasUrgencyLessThan(@Nonnull TopicUrgency value) {
    return new ByUrgencyLessThan(value);
  }

  static @Nonnull ByLastActiveAfterOrAt topicWasLastActiveAfterOrAt(@Nonnull Instant instant) {
    return new ByLastActiveAfterOrAt(instant);
  }

  static @Nonnull ByLastActiveBefore topicWasLastActiveBefore(@Nonnull Instant instant) {
    return new ByLastActiveBefore(instant);
  }

  static @Nonnull ByCreatedAfterOrAt topicWasCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore topicWasCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByCreatorUserIdIn userIsCreatorOfTheTopic(@Nonnull UserIdExt userId) {
    return new ByCreatorUserIdIn(Set.of(userId));
  }

  static @Nonnull ByAssignedLabel topicHasLabelInHierarchyOfLabelWithIdIn(
      @Nonnull Set<LabelIdExt> labelIds) {
    return new ByAssignedLabel(LabelSpecification.labelIdIsIn(labelIds));
  }

  static @Nonnull ByAssignment userIsAssignedStudent(@Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAssignedCandidate(userId));
  }

  static @Nonnull ByAssignment assignmentOfTopicHasIdIn(
      @Nonnull Set<AssignmentIdExt> assignmentIds) {
    return new ByAssignment(AssignmentSpecification.assignmentIdIsIn(assignmentIds));
  }

  static @Nonnull ByAssignment topicIsPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsPublished());
  }

  static @Nonnull ByAssignment topicIsNotPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsNotPublished());
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheTopic(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheTopic(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  record ByIdIn(@Nonnull Set<TopicIdExt> ids) implements TopicSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> topicDbIds) implements TopicSpecification {}

  record ByTombstoned(boolean value) implements TopicSpecification {}

  record ByTextSearch(@Nonnull String value) implements TopicSpecification {}

  record ByUrgencyGreaterThanOrEqualTo(@Nonnull TopicUrgency value) implements TopicSpecification {}

  record ByUrgencyLessThan(@Nonnull TopicUrgency value) implements TopicSpecification {}

  record ByLastActiveAfterOrAt(@Nonnull Instant instant) implements TopicSpecification {}

  record ByLastActiveBefore(@Nonnull Instant instant) implements TopicSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements TopicSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements TopicSpecification {}

  record ByCreatorUserIdIn(@Nonnull Set<UserIdExt> userIds) implements TopicSpecification {}

  record ByAssignedLabel(@Nonnull Specification<Label> labelSpecification)
      implements TopicSpecification {}

  record ByAssignment(@Nonnull Specification<Assignment> assignmentSpecification)
      implements TopicSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification) implements TopicSpecification {}
}
