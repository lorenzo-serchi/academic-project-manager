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
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicBody;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicUrgency;

@ApplicationScoped
public class TopicDomainService {

  private final AssignmentDomainService assignmentDomainService;
  private final TopicRepository topicRepository;

  @Inject
  public TopicDomainService(
      @Nonnull AssignmentDomainService assignmentDomainService,
      @Nonnull TopicRepository topicRepository) {
    this.assignmentDomainService = assignmentDomainService;
    this.topicRepository = topicRepository;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code assignment} is expected to be loaded with its {@code space} and {@code task}.
   *   <li>{@code labels} are expected to be loaded with their {@code space}.
   * </ul>
   */
  public @Nonnull Topic createTopic(
      @Nonnull Assignment assignment,
      @Nonnull TopicTitle title,
      @Nonnull TopicBody body,
      @Nonnull SpaceMember creator,
      @Nonnull TopicUrgency urgency,
      @Nonnull Set<Label> labels,
      @Nonnull Instant now) {
    getTopicCreationAssertion().assertFor(assignment, creator);
    final Topic topic =
        TopicFactory.newTopicBuilder(assignment, title, body, creator, now)
            .urgency(urgency)
            .labels(labels)
            .build();
    topicRepository.add(topic);
    return topic;
  }

  public void changeTopicTitle(
      @Nonnull Topic topic, @Nonnull TopicTitle title, @Nonnull Instant now) {
    topic.changeTitle(title, now);
  }

  public void changeTopicBody(@Nonnull Topic topic, @Nonnull TopicBody body, @Nonnull Instant now) {
    topic.changeBody(body, now);
  }

  public void changeTopicUrgency(
      @Nonnull Topic topic, @Nonnull TopicUrgency urgency, @Nonnull Instant now) {
    topic.changeUrgency(urgency, now);
  }

  public void changeTopicLockedStatus(@Nonnull Topic topic, boolean locked, @Nonnull Instant now) {
    if (locked) {
      topic.lock(now);
    } else {
      topic.unlock(now);
    }
  }

  /**
   * <strong>Performance note</strong>:
   *
   * <ul>
   *   <li>the {@code topic} is expected to be loaded with its {@code assignment} (and its {@code
   *       space}).
   *   <li>the {@code label} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public void addLabelToTopic(@Nonnull Topic topic, @Nonnull Label label, @Nonnull Instant now) {
    final TopicLabelAssignment topicLabelAssignment = topic.addLabel(label, now);
    topicRepository.addTopicLabelAssignment(topicLabelAssignment, Topic.MAX_LABELS);
  }

  public void removeLabelFromTopic(
      @Nonnull Topic topic, @Nonnull Label label, @Nonnull Instant now) {
    topic.removeLabel(label, now);
    topicRepository.removeTopicLabelAssignment(topic, label);
  }

  public void tombstoneTopic(@Nonnull Topic topic, @Nonnull Instant now) {
    topic.tombstone(now);
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code assignment} is expected to be loaded with its {@code space}.
   *   <li>0-3 queries are performed.
   * </ul>
   */
  public @Nonnull DomainCapability canCreateTopic(
      @Nonnull Assignment assignment, @Nullable SpaceMember creator) {
    return creator == null
        ? DomainCapability.fromDomainException(TopicException::ofCreatableOnlyByParticipants)
        : DomainCapability.fromDomainAssertion(getTopicCreationAssertion(), assignment, creator);
  }

  public @Nonnull DomainCapability canAddTopicLabels(@Nonnull Topic topic) {
    return DomainCapability.fromDomainAssertion(Topic.labelAddition, topic);
  }

  public @Nonnull DomainCapability canRemoveTopicLabels(@Nonnull Topic topic) {
    return DomainCapability.fromDomainAssertion(Topic.labelRemoval, topic);
  }

  public @Nonnull DomainCapability canLockTopic(@Nonnull Topic topic) {
    return DomainCapability.fromDomainAssertion(Topic.locking, topic);
  }

  public @Nonnull DomainCapability canUnlockTopic(@Nonnull Topic topic) {
    return DomainCapability.fromDomainAssertion(Topic.unLocking, topic);
  }

  public @Nonnull DomainCapability canChangeTopicTitle(@Nonnull Topic topic) {
    return DomainCapability.fromDomainAssertion(Topic.titleChange, topic);
  }

  public @Nonnull DomainCapability canChangeTopicBody(@Nonnull Topic topic) {
    return DomainCapability.fromDomainAssertion(Topic.bodyChange, topic);
  }

  public @Nonnull DomainCapability canChangeTopicUrgency(@Nonnull Topic topic) {
    return DomainCapability.fromDomainAssertion(Topic.urgencyChange, topic);
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code assignment} is expected to be loaded with its {@code space}.
   *   <li>0-3 queries are performed.
   * </ul>
   */
  private @Nonnull BiDomainAssertion<Assignment, SpaceMember> getTopicCreationAssertion() {
    return (assignment, creator, runner) -> {
      if (assignment.isArchived()) {
        runner.addException(TopicException::ofNotCreatableInArchivedAssignment);
      }
      if (assignmentDomainService.isUserNotParticipating(assignment, creator.getUserId())) {
        runner.addException(TopicException::ofCreatableOnlyByParticipants);
      }
    };
  }
}
