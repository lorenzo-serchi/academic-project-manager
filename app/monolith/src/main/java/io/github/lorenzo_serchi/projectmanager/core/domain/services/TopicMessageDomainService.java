/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageText;

@ApplicationScoped
public class TopicMessageDomainService {

  /**
   * <strong>Performance note</strong>: {@code topicMessage} is expected to be loaded with its
   * {@code topic}.
   */
  private static final DomainAssertion<TopicMessage> topicMessageTextChange =
      (topicMessage, runner) -> {
        if (topicMessage.getTopic().isLocked()) {
          runner.addException(TopicMessageException::ofTextNotChangeableInLockedTopic);
        }
      };

  /**
   * <strong>Performance note</strong>: {@code message} is expected to be loaded with its {@code
   * topic} (and its {@code assignment}).
   */
  private static final DomainAssertion<TopicMessage> tombstoning =
      (topicMessage, runner) -> {
        if (topicMessage.getTopic().getAssignment().isArchived()) {
          runner.addException(TopicMessageException::ofNotTombstoneableInArchivedAssignment);
        }
      };

  private final AssignmentDomainService assignmentDomainService;
  private final TopicMessageRepository topicMessageRepository;
  private final TopicRepository topicRepository;

  @Inject
  public TopicMessageDomainService(
      @Nonnull AssignmentDomainService assignmentDomainService,
      @Nonnull TopicMessageRepository topicMessageRepository,
      @Nonnull TopicRepository topicRepository) {
    this.assignmentDomainService = assignmentDomainService;
    this.topicMessageRepository = topicMessageRepository;
    this.topicRepository = topicRepository;
  }

  /**
   * <strong>Performance note</strong>: the {@code topic} is expected to be loaded with its {@code
   * assignment} (and its {@code space}).
   */
  public @Nonnull TopicMessage addMessageToTopic(
      @Nonnull Topic topic,
      @Nullable TopicMessage parentMessage,
      @Nonnull TopicMessageText text,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    getTopicMessageCreationAssertion().assertFor(topic, creator);
    final TopicMessage message =
        TopicMessageFactory.initializeMessage(topic, parentMessage, text, creator, now);
    topicMessageRepository.add(message);
    topicRepository.increaseTopicMessagesCount(topic, Topic.MAX_MESSAGES);
    return message;
  }

  public void changeTopicMessageText(
      @Nonnull TopicMessage message, @Nonnull TopicMessageText updatedText, @Nonnull Instant now) {
    message.changeText(updatedText, now);
  }

  public void tombstoneTopicMessage(@Nonnull TopicMessage message, @Nonnull Instant now) {
    message.tombstone(now);
  }

  /**
   * <strong>Performance note</strong>: {@code topic} is expected to be loaded with its {@code
   * assignment} (and its {@code space}).
   */
  public @Nonnull DomainCapability canAddMessageToTopic(
      @Nonnull Topic topic, @Nullable TopicMessage parentMessage, @Nullable SpaceMember creator) {
    if (creator == null) {
      return DomainCapability.fromDomainException(
          TopicMessageException::ofCreatableOnlyByParticipants);
    } else {
      return parentMessage == null
          ? DomainCapability.fromDomainAssertion(getTopicMessageCreationAssertion(), topic, creator)
          : DomainCapability.fromDomainAssertion(getTopicMessageCreationAssertion(), topic, creator)
              .and(parentMessage.canAddChild());
    }
  }

  /**
   * <strong>Performance note</strong>: the {@code message} is expected to be loaded with its {@code
   * topic}.
   */
  public @Nonnull DomainCapability canChangeMessageText(@Nonnull TopicMessage message) {
    return DomainCapability.fromDomainAssertion(topicMessageTextChange, message);
  }

  /**
   * <strong>Performance note</strong>: {@code message} is expected to be loaded with its {@code
   * topic} (and its {@code assignment}).
   */
  public @Nonnull DomainCapability canTombstoneMessage(@Nonnull TopicMessage message) {
    return DomainCapability.fromDomainAssertion(tombstoning, message);
  }

  /**
   * <strong>Performance note</strong>: {@code topic} is expected to be loaded with its {@code
   * assignment}.
   */
  private @Nonnull BiDomainAssertion<Topic, SpaceMember> getTopicMessageCreationAssertion() {
    return (topic, creator, runner) -> {
      if (topic.isLocked()) {
        runner.addException(TopicMessageException::ofNotCreatableInLockedTopic);
      }
      if (topic.getMessagesCount() == Topic.MAX_MESSAGES) {
        runner.addException(TopicException.ofMessagesLimitReached(Topic.MAX_MESSAGES));
      }
      if (assignmentDomainService.isSpaceMemberNotParticipating(topic.getAssignment(), creator)) {
        runner.addException(TopicMessageException::ofCreatableOnlyByParticipants);
      }
    };
  }
}
