/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.smallrye.reactive.messaging.annotations.Blocking;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.IOException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.DomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util.AggregateType;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.announcement.event.AnnouncementEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.assignment.dto.AssignmentEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.faq.dto.FaqEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.label.dto.LabelEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.progressreview.event.AssignmentProgressReviewEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto.RequestEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto.ResourceEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resourcecomment.dto.ResourceCommentEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.space.dto.SpaceEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.spacemember.dto.SpaceMemberEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task.dto.TaskEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team.dto.TeamEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.teammember.dto.TeamMemberEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topic.dto.TopicEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topicmessage.dto.TopicMessageEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.user.dto.UserEventDto;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class DomainEventConsumer {

  private static final Logger log = LoggerFactory.getLogger(DomainEventConsumer.class);
  private final ObjectMapper objectMapper;
  private final DomainEventDispatcher eventDispatcher;

  @Inject
  public DomainEventConsumer(
      @Nonnull ObjectMapper objectMapper, @Nonnull DomainEventDispatcher eventDispatcher) {
    this.objectMapper = objectMapper;
    this.eventDispatcher = eventDispatcher;
  }

  @Incoming(AggregateType.ANNOUNCEMENT)
  @Blocking
  public void onAnnouncementEvent(String payload) {
    onEvent(payload, AnnouncementEventDto.class);
  }

  @Incoming(AggregateType.ASSIGNMENT)
  @Blocking
  public void onAssignmentEvent(String payload) {
    onEvent(payload, AssignmentEventDto.class);
  }

  @Incoming(AggregateType.ASSIGNMENT_PROGRESS_REVIEW)
  @Blocking
  public void onAssignmentProgressReviewEvent(String payload) {
    onEvent(payload, AssignmentProgressReviewEventDto.class);
  }

  @Incoming(AggregateType.FAQ)
  @Blocking
  public void onFaqEvent(String payload) {
    onEvent(payload, FaqEventDto.class);
  }

  @Incoming(AggregateType.LABEL)
  @Blocking
  public void onLabelEvent(String payload) {
    onEvent(payload, LabelEventDto.class);
  }

  @Incoming(AggregateType.REQUEST)
  @Blocking
  public void onRequestEvent(String payload) {
    onEvent(payload, RequestEventDto.class);
  }

  @Incoming(AggregateType.RESOURCE)
  @Blocking
  public void onResourceEvent(String payload) {
    onEvent(payload, ResourceEventDto.class);
  }

  @Incoming(AggregateType.RESOURCE_COMMENT)
  @Blocking
  public void onResourceCommentEvent(String payload) {
    onEvent(payload, ResourceCommentEventDto.class);
  }

  @Incoming(AggregateType.SPACE)
  @Blocking
  public void onSpaceEvent(String payload) {
    onEvent(payload, SpaceEventDto.class);
  }

  @Incoming(AggregateType.SPACE_MEMBER)
  @Blocking
  public void onSpaceMemberEvent(String payload) {
    onEvent(payload, SpaceMemberEventDto.class);
  }

  @Incoming(AggregateType.TASK)
  @Blocking
  public void onTaskEvent(String payload) {
    onEvent(payload, TaskEventDto.class);
  }

  @Incoming(AggregateType.TEAM)
  @Blocking
  public void onTeamEvent(String payload) {
    onEvent(payload, TeamEventDto.class);
  }

  @Incoming(AggregateType.TEAM_MEMBER)
  @Blocking
  public void onTeamMemberEvent(String payload) {
    onEvent(payload, TeamMemberEventDto.class);
  }

  @Incoming(AggregateType.TOPIC)
  @Blocking
  public void onTopicEvent(String payload) {
    onEvent(payload, TopicEventDto.class);
  }

  @Incoming(AggregateType.TOPIC_MESSAGE)
  @Blocking
  public void onTopicMessageEvent(String payload) {
    onEvent(payload, TopicMessageEventDto.class);
  }

  @Incoming(AggregateType.USER)
  @Blocking
  public void onUserEvent(String payload) {
    onEvent(payload, UserEventDto.class);
  }

  // FIXME [maintainability] there is no version check on the event (check that it is version 1)
  private <T extends DomainEventDto> void onEvent(
      @Nonnull String payload, @Nonnull Class<T> eventType) {
    try {
      final DomainEventDto event = objectMapper.readValue(payload, eventType);
      eventDispatcher.dispatch(event);
    } catch (IOException e) {
      log.error("Unable to parse event as type {}", eventType, e);
      throw new RuntimeException(e);
    }
  }
}
