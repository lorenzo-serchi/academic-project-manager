/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class TopicException extends DomainException {

  private TopicException(@Nonnull DomainError domainError, Serializable... args) {
    super(domainError, args);
  }

  public static @Nonnull TopicException ofNotFound(@Nonnull TopicIdExt topicId) {
    return new TopicException(TopicError.NOT_FOUND, topicId.toString());
  }

  public static @Nonnull TopicException ofNotFound(@Nonnull String topicIdString) {
    return new TopicException(TopicError.NOT_FOUND, topicIdString);
  }

  public static @Nonnull TopicException ofTopicWithTitleAlreadyExists() {
    return new TopicException(TopicError.EXISTS_WITH_TITLE);
  }

  public static @Nonnull TopicException ofAlreadyLocked() {
    return new TopicException(TopicError.ALREADY_LOCKED);
  }

  public static @Nonnull TopicException ofAlreadyUnlocked() {
    return new TopicException(TopicError.ALREADY_UNLOCKED);
  }

  public static @Nonnull TopicException ofAlreadyTombstoned() {
    return new TopicException(TopicError.ALREADY_TOMBSTONED);
  }

  public static @Nonnull TopicException ofNotCreatableInArchivedAssignment() {
    return new TopicException(TopicError.NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT);
  }

  public static @Nonnull TopicException ofTitleNotChangeableOfLockedTopic() {
    return new TopicException(TopicError.LOCKED_TITLE_NOT_CHANGEABLE);
  }

  public static @Nonnull TopicException ofBodyNotChangeableOfLockedTopic() {
    return new TopicException(TopicError.LOCKED_BODY_NOT_CHANGEABLE);
  }

  public static @Nonnull TopicException ofCreatableOnlyByParticipants() {
    return new TopicException(TopicError.CREATABLE_ONLY_BY_PARTICIPANTS);
  }

  public static @Nonnull TopicException ofMessagesLimitReached(int messagesLimit) {
    return new TopicException(TopicError.MESSAGES_LIMIT_REACHED, messagesLimit);
  }

  public static @Nonnull TopicException ofLabelAlreadyAssigned() {
    return new TopicException(TopicError.LABEL_ALREADY_ASSIGNED);
  }

  public static @Nonnull TopicException ofLabelsLimitReached(int labelsLimit) {
    return new TopicException(TopicError.LABELS_LIMIT_REACHED, labelsLimit);
  }

  public static @Nonnull TopicException ofLabelAndTopicBelongToDifferentSpaces() {
    return new TopicException(TopicError.LABEL_AND_TOPIC_BELONG_TO_DIFFERENT_SPACES);
  }

  /** Errors that may occur in the context of a topic. */
  public enum TopicError implements DomainError {
    /** The topic could not be found. */
    NOT_FOUND("topic.not_found"),

    /** A topic with the given title already exists in the space. */
    EXISTS_WITH_TITLE("topic.exists_with_title"),

    /** The topic is already locked. */
    ALREADY_LOCKED("topic.already_locked"),

    /** The topic is already unlocked. */
    ALREADY_UNLOCKED("topic.already_unlocked"),

    /** The topic is already tombstoned. */
    ALREADY_TOMBSTONED("topic.already_tombstoned"),

    /** Cannot create a topic in an archived assignment. */
    NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT("topic.not_creatable_in_archived_assignment"),

    /** Title of a locked topic is not changeable. */
    LOCKED_TITLE_NOT_CHANGEABLE("topic.locked_forbids_changing_title"),

    /** Body of a locked topic is not changeable. */
    LOCKED_BODY_NOT_CHANGEABLE("topic.locked_forbids_changing_body"),

    /** Creator must be a participant of the assignment. */
    CREATABLE_ONLY_BY_PARTICIPANTS("topic.creatable_only_by_participants"),

    /** Maximum number of messages for a topic has been reached. */
    MESSAGES_LIMIT_REACHED("topic.messages_limit_reached"),

    /** A label has already been assigned to the topic. */
    LABEL_ALREADY_ASSIGNED("topic.label_already_assigned"),

    /** Maximum number of labels for a topic has been reached. */
    LABELS_LIMIT_REACHED("topic.labels_limit_reached"),

    /** The label and topic belong to different spaces. */
    LABEL_AND_TOPIC_BELONG_TO_DIFFERENT_SPACES("topic.label_and_topic_belong_to_different_spaces");

    private final String errorId;

    TopicError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
