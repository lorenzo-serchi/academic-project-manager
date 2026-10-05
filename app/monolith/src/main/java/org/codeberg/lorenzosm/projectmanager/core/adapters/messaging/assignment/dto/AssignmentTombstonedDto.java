/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.dto.AbstractDomainEventDto;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.util.JsonEventSerialization;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.out.AssignmentStatusDto;

@JsonTypeName(AssignmentTombstonedDto.TYPE)
public final class AssignmentTombstonedDto extends AssignmentEventDto {

  static final String TYPE = "AssignmentTombstoned";
  private final Payload payload;

  public AssignmentTombstonedDto(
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

  public record Payload(@Nonnull AssignmentStatusDto status) {
    public Payload {
      Objects.requireNonNull(status);
    }
  }
}
