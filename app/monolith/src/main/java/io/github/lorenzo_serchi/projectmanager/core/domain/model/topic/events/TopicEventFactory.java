/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicLabelAssignment;

public final class TopicEventFactory extends DomainEventFactory {

  private TopicEventFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull TopicCreated topicCreated(@Nonnull Topic topic) {
    return new TopicCreated(
        randomId(),
        topic.getCreatedAt(),
        topic.getTopicId(),
        topic.getTitle(),
        topic.getAssignment().getAssignmentId(),
        topic.getAssignment().getTask().getTitle());
  }

  /**
   * <strong>Performance note</strong>: {@code topicLabelAssignment} is expected to be loaded with
   * its {@code topic} and {@code label}.
   */
  public static @Nonnull LabelAssignedToTopic labelAssigned(
      @Nonnull TopicLabelAssignment topicLabelAssignment, @Nonnull Instant timestamp) {
    return new LabelAssignedToTopic(
        randomId(),
        timestamp,
        topicLabelAssignment.getTopic().getTopicId(),
        topicLabelAssignment.getLabel().getLabelId());
  }

  public static @Nonnull LabelRemovedFromTopic labelRemoved(
      @Nonnull Topic topic, @Nonnull Label label, @Nonnull Instant timestamp) {
    return new LabelRemovedFromTopic(randomId(), timestamp, topic.getTopicId(), label.getLabelId());
  }
}
