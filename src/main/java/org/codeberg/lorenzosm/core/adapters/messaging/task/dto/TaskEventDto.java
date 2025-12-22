/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.task.dto;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.adapters.messaging.Aggregates;
import org.codeberg.lorenzosm.common.adapters.messaging.dto.AbstractDomainEventDto;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
public abstract sealed class TaskEventDto extends AbstractDomainEventDto
    permits TaskAssignedDto, TaskEndedDto, TaskProgressChangedDto, TaskPublishedDto {

  private static final String AGGREGATE_TYPE = Aggregates.TASK;

  protected TaskEventDto(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull String type,
      @Nonnull String aggregateId,
      @Nullable JsonNode payloadJson) {
    super(id, timestamp, type, aggregateId, AGGREGATE_TYPE, payloadJson);
  }
}
