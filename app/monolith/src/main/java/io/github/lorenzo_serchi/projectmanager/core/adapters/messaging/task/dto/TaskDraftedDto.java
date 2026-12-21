/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.AbstractDomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util.JsonEventSerialization;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task.dto.TaskCreatedDto.Payload;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskStatusDto;

@JsonTypeName(TaskDraftedDto.TYPE)
public final class TaskDraftedDto extends TaskEventDto {

  static final String TYPE = "TaskDrafted";
  private final Payload payload;

  @JsonCreator
  public TaskDraftedDto(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @JsonProperty(AbstractDomainEventDto.AGGREGATE_ID_KEY) @Nonnull String aggregateId,
      @Nonnull Payload payload) {
    super(id, timestamp, TYPE, aggregateId, JsonEventSerialization.toJson(payload));
    this.payload = payload;
  }

  @Override
  public @Nonnull Payload payload() {
    return payload;
  }

  public record Payload(@Nonnull TaskStatusDto previousStatus) {
    public Payload {
      Objects.requireNonNull(previousStatus);
    }
  }
}
