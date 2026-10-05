/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.team.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.dto.AbstractDomainEventDto;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.util.JsonEventSerialization;

@JsonTypeName(TeamDiscoverabilityChangedDto.TYPE)
public final class TeamDiscoverabilityChangedDto extends TeamEventDto {

  static final String TYPE = "TeamDiscoverabilityChanged";
  private final Payload payload;

  @JsonCreator
  public TeamDiscoverabilityChangedDto(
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

  public record Payload(boolean discoverable) {}
}
