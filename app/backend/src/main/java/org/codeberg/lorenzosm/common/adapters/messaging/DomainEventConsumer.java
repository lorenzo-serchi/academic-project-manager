/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com> 
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.smallrye.reactive.messaging.annotations.Blocking;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.io.IOException;
import org.codeberg.lorenzosm.common.adapters.messaging.dto.DomainEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.announcement.event.AnnouncementEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.progressreview.event.AssignmentProgressReviewEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.request.dto.RequestEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.space.dto.SpaceEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.spacemember.dto.SpaceMemberEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.task.dto.TaskEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.team.dto.TeamEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.topic.dto.TopicEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.user.dto.UserEventDto;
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

  // TODO: listen to all other topics too

  @Incoming(Aggregates.ANNOUNCEMENT)
  @Blocking
  public void onAnnouncementEvent(String payload) {
    onEvent(payload, AnnouncementEventDto.class);
  }

  @Incoming(Aggregates.ASSIGNMENT)
  @Blocking
  public void onAssignmentEvent(String payload) {
    onEvent(payload, AssignmentEventDto.class);
  }

  @Incoming(Aggregates.ASSIGNMENT_PROGRESS_REVIEW)
  @Blocking
  public void onAssignmentProgressReviewEvent(String payload) {
    onEvent(payload, AssignmentProgressReviewEventDto.class);
  }

  @Incoming(Aggregates.REQUEST)
  @Blocking
  public void onRequestEvent(String payload) {
    onEvent(payload, RequestEventDto.class);
  }

  @Incoming(Aggregates.SPACE)
  @Blocking
  public void onSpaceEvent(String payload) {
    onEvent(payload, SpaceEventDto.class);
  }

  @Incoming(Aggregates.SPACE_MEMBER)
  @Blocking
  public void onSpaceMemberEvent(String payload) {
    onEvent(payload, SpaceMemberEventDto.class);
  }

  @Incoming(Aggregates.TASK)
  @Blocking
  public void onTaskEvent(String payload) {
    onEvent(payload, TaskEventDto.class);
  }

  @Incoming(Aggregates.TEAM)
  @Blocking
  public void onTeamEvent(String payload) {
    onEvent(payload, TeamEventDto.class);
  }

  @Incoming(Aggregates.TOPIC)
  @Blocking
  public void onTopicEvent(String payload) {
    onEvent(payload, TopicEventDto.class);
  }

  @Incoming(Aggregates.USER)
  @Blocking
  public void onUserEvent(String payload) {
    onEvent(payload, UserEventDto.class);
  }

  // FIXME: there is no version check on the event (check that it is version 1)
  private <T extends DomainEventDto> void onEvent(
      @Nonnull String payload, @Nonnull Class<T> eventType) {
    try {
      final DomainEventDto event = objectMapper.readValue(payload, eventType);
      eventDispatcher.dispatch(event);
    } catch (IOException e) {
      log.error("Unable to parse event as type {}", eventType, e);
    }
  }
}
