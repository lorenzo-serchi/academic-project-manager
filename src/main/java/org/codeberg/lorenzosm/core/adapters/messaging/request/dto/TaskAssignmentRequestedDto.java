/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.request.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.adapters.messaging.JsonEventSerialization;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentEndedDto.Payload;

@JsonTypeName(TaskAssignmentRequestedDto.TYPE)
public final class TaskAssignmentRequestedDto extends RequestEventDto {

  static final String TYPE = "TaskAssignmentRequested";
  private final Payload payload;

  @JsonCreator
  public TaskAssignmentRequestedDto(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull String aggregateId,
      @Nonnull Payload payload) {
    super(id, timestamp, TYPE, aggregateId, JsonEventSerialization.toJson(payload));
    this.payload = payload;
  }

  @Override
  public @Nonnull Payload payload() {
    return payload;
  }

  public record Payload(
      @Nonnull String teamId,
      @Nonnull String taskId,
      @Nonnull String taskTitle,
      @Nonnull String spaceId,
      @Nonnull String spaceName,
      @Nonnull String message,
      @Nonnull String requesterUserId)
      implements RequestEventPayloadDto {}
}
