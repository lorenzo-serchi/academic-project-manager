/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.Topic;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface TopicMessageSpecification extends LeafSpecification<TopicMessage> {

  static @Nonnull ByIdIn messageIdIs(@Nonnull TopicMessageIdExt messageId) {
    return new ByIdIn(Set.of(messageId));
  }

  static @Nonnull ByDbIdIn messageIs(@Nonnull TopicMessage message) {
    return new ByDbIdIn(Set.of(message.getIdNonNull()));
  }

  static @Nonnull ByTombstoned messageIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByCreatorUserIdIn messageIsCreatedBy(@Nonnull UserIdExt userId) {
    return new ByCreatorUserIdIn(Set.of(userId));
  }

  static @Nonnull ByParent parentMessageIdIs(@Nonnull TopicMessageIdExt parentId) {
    return new ByParent(messageIdIs(parentId));
  }

  static @Nonnull ByParentDbIdIn parentMessageIs(@Nonnull TopicMessage parent) {
    return new ByParentDbIdIn(Set.of(parent.getIdNonNull()));
  }

  static @Nonnull ByRoot messageHasNoParent() {
    return new ByRoot(true);
  }

  static @Nonnull ByTopic topicOfMessageHasId(@Nonnull TopicIdExt topicId) {
    return new ByTopic(TopicSpecification.topicIdIs(topicId));
  }

  static @Nonnull ByAssignment messageIsNotPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsNotPublished());
  }

  static @Nonnull ByAssignment userIsAssignedCandidate(@Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAssignedCandidate(userId));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheMessage(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheMessage(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  record ByIdIn(@Nonnull Set<TopicMessageIdExt> ids) implements TopicMessageSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> topicMessageDbIds) implements TopicMessageSpecification {}

  record ByTombstoned(boolean value) implements TopicMessageSpecification {}

  record ByCreatorUserIdIn(@Nonnull Set<UserIdExt> userIds) implements TopicMessageSpecification {}

  record ByParent(@Nonnull Specification<TopicMessage> parentMessageSpecification)
      implements TopicMessageSpecification {}

  record ByParentDbIdIn(@Nonnull Set<Long> parentMessagesDbIds)
      implements TopicMessageSpecification {}

  record ByRoot(boolean value) implements TopicMessageSpecification {}

  record ByTopic(@Nonnull Specification<Topic> topicSpecification)
      implements TopicMessageSpecification {}

  record ByAssignment(@Nonnull Specification<Assignment> assignmentSpecification)
      implements TopicMessageSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements TopicMessageSpecification {}
}
