/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto;

import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;

@JsonTypeName(AssignmentPublishedDto.TYPE)
public final class AssignmentPublishedDto extends AssignmentEventDto {

  static final String TYPE = "AssignmentPublished";

  public AssignmentPublishedDto(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull String aggregateId) {
    super(id, timestamp, TYPE, aggregateId, null);
  }
}
