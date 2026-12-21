/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class TopicMessageException extends DomainException {

  private TopicMessageException(
      @Nonnull TopicMessageError topicMessageError, Serializable... args) {
    super(topicMessageError, args);
  }

  public static @Nonnull TopicMessageException ofNotFound(
      @Nonnull TopicMessageIdExt topicMessageId) {
    return new TopicMessageException(TopicMessageError.NOT_FOUND, topicMessageId.toString());
  }

  public static @Nonnull TopicMessageException ofNotFound(@Nonnull String topicMessageIdString) {
    return new TopicMessageException(TopicMessageError.NOT_FOUND, topicMessageIdString);
  }

  public static @Nonnull TopicMessageException ofAlreadyTombstoned() {
    return new TopicMessageException(TopicMessageError.ALREADY_TOMBSTONED);
  }

  public static @Nonnull TopicMessageException ofNotTombstoneableInArchivedAssignment() {
    return new TopicMessageException(TopicMessageError.NOT_TOMBSTONEABLE_IN_ARCHIVED_ASSIGNMENT);
  }

  public static @Nonnull TopicMessageException ofNotCreatableInLockedTopic() {
    return new TopicMessageException(TopicMessageError.NOT_CREATABLE_IN_LOCKED_TOPIC);
  }

  public static @Nonnull TopicMessageException ofCreatableOnlyByParticipants() {
    return new TopicMessageException(TopicMessageError.CREATABLE_ONLY_BY_PARTICIPANTS);
  }

  public static @Nonnull TopicMessageException ofParentHasDifferentTopic() {
    return new TopicMessageException(TopicMessageError.PARENT_HAS_DIFFERENT_TOPIC);
  }

  public static @Nonnull TopicMessageException ofDepthLimitReached(int maxDepth) {
    return new TopicMessageException(TopicMessageError.DEPTH_LIMIT_REACHED, maxDepth);
  }

  public static @Nonnull TopicMessageException ofRepliesLimitReached(int maxReplies) {
    return new TopicMessageException(TopicMessageError.REPLIES_LIMIT_REACHED, maxReplies);
  }

  public static @Nonnull TopicMessageException ofTextNotChangeableInLockedTopic() {
    return new TopicMessageException(TopicMessageError.TEXT_NOT_CHANGEABLE_IN_LOCKED_TOPIC);
  }

  /** Errors that may occur in the context of a topic message. */
  public enum TopicMessageError implements DomainError {
    /** The message could not be found. */
    NOT_FOUND("topic_message.not_found"),

    /** Topic message is already tombstoned. */
    ALREADY_TOMBSTONED("topic_message.already_tombstoned"),

    /** Cannot tombstone message in an archived assignment. */
    NOT_TOMBSTONEABLE_IN_ARCHIVED_ASSIGNMENT(
        "topic_message.not_tombstoneable_in_archived_assignment"),

    /** Cannot create a message in a locked topic. */
    NOT_CREATABLE_IN_LOCKED_TOPIC("topic_message.not_creatable_in_locked_topic"),

    /** Only participants can create a message. */
    CREATABLE_ONLY_BY_PARTICIPANTS("topic_message.creatable_only_by_participants"),

    /** Topic message and its parent do not belong to the same topic. */
    PARENT_HAS_DIFFERENT_TOPIC("topic_message.parent_has_different_topic"),

    /** Maximum depth of the message hierarchy has been reached. */
    DEPTH_LIMIT_REACHED("topic_message.depth_limit_reached"),

    /** Maximum replies of the message has been reached. */
    REPLIES_LIMIT_REACHED("topic_message.replies_limit_reached"),

    /** Text of a message cannot be changed in a locked topic. */
    TEXT_NOT_CHANGEABLE_IN_LOCKED_TOPIC("topic_message.text_not_changeable_in_locked_topic");

    private final String errorId;

    TopicMessageError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
