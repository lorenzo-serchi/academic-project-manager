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

@JsonTypeName(TeamVerificationRequestedDto.TYPE)
public final class TeamVerificationRequestedDto extends RequestEventDto {

  static final String TYPE = "TeamVerificationRequested";
  private final Payload payload;

  @JsonCreator
  public TeamVerificationRequestedDto(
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
      @Nonnull String spaceId,
      @Nonnull String spaceName,
      @Nonnull String message,
      @Nonnull String requesterUserId)
      implements RequestEventPayloadDto {}
}
