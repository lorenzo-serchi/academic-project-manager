/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.task.dto;

import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;

@JsonTypeName(TaskPublishedDto.TYPE)
public final class TaskPublishedDto extends TaskEventDto {

  static final String TYPE = "TaskPublished";

  public TaskPublishedDto(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull String aggregateId) {
    super(id, timestamp, TYPE, aggregateId, null);
  }
}
