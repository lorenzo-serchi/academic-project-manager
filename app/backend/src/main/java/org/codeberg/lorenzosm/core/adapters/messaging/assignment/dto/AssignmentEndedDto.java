/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.math.BigDecimal;
import java.time.Instant;
import org.codeberg.lorenzosm.common.adapters.messaging.JsonEventSerialization;

@JsonTypeName(AssignmentEndedDto.TYPE)
public final class AssignmentEndedDto extends AssignmentEventDto {

  static final String TYPE = "AssignmentEnded";
  private final Payload payload;

  @JsonCreator
  public AssignmentEndedDto(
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

  public record Payload(@Nonnull BigDecimal value, boolean honors) {}
}
