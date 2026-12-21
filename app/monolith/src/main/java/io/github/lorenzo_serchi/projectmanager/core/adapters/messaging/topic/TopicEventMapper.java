/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topic;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topic.dto.LabelAssignedToTopicDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topic.dto.LabelRemovedFromTopicDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topic.dto.TopicCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topic.dto.TopicEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events.LabelAssignedToTopic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events.LabelRemovedFromTopic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events.TopicCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events.TopicEvent;

@ApplicationScoped
public class TopicEventMapper implements DomainEventMapper<TopicIdExt, TopicEvent, TopicEventDto> {

  @Override
  public @Nonnull TopicEventDto toDto(@Nonnull TopicEvent topicEvent) {
    return switch (topicEvent) {
      case TopicCreated topicCreated -> serializeEvent(topicCreated);
      case LabelAssignedToTopic labelAssignedToTopic -> serializeEvent(labelAssignedToTopic);
      case LabelRemovedFromTopic labelRemovedFromTopic -> serializeEvent(labelRemovedFromTopic);
    };
  }

  private @Nonnull TopicCreatedDto serializeEvent(@Nonnull TopicCreated topicCreated) {
    return new TopicCreatedDto(
        topicCreated.id(),
        topicCreated.timestamp(),
        topicCreated.aggregateId().toString(),
        new TopicCreatedDto.Payload(
            topicCreated.title().getText(),
            topicCreated.assignmentId().toString(),
            topicCreated.taskTitle().getText()));
  }

  private @Nonnull LabelAssignedToTopicDto serializeEvent(
      @Nonnull LabelAssignedToTopic labelAssignedToTopic) {
    return new LabelAssignedToTopicDto(
        labelAssignedToTopic.id(),
        labelAssignedToTopic.timestamp(),
        labelAssignedToTopic.aggregateId().toString(),
        new LabelAssignedToTopicDto.Payload(labelAssignedToTopic.labelId().toString()));
  }

  private @Nonnull LabelRemovedFromTopicDto serializeEvent(
      @Nonnull LabelRemovedFromTopic labelRemovedFromTopic) {
    return new LabelRemovedFromTopicDto(
        labelRemovedFromTopic.id(),
        labelRemovedFromTopic.timestamp(),
        labelRemovedFromTopic.aggregateId().toString(),
        new LabelRemovedFromTopicDto.Payload(labelRemovedFromTopic.labelId().toString()));
  }
}
