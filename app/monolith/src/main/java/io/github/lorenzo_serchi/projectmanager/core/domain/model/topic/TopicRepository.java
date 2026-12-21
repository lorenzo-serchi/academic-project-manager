/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic.TopicLoadableField;

public interface TopicRepository extends Repository<Topic, TopicIdExt, TopicLoadableField> {

  /**
   * Adds the {@code topicLabelAssignment} and updates the topic's {@code labelsCount}.
   *
   * @throws TopicException if {@code labelsCount} would exceed {@code labelsLimit}.
   */
  void addTopicLabelAssignment(@Nonnull TopicLabelAssignment topicLabelAssignment, int labelsLimit);

  /**
   * Removes the {@code TopicLabelAssignment} identified by {@code topic} and {@code label}, and
   * updates the topic's {@code labelsCount}.
   */
  void removeTopicLabelAssignment(@Nonnull Topic topic, @Nonnull Label label);

  void increaseTopicMessagesCount(@Nonnull Topic topic, int messagesLimit);

  void decreaseTopicMessagesCount(@Nonnull Topic topic);
}
