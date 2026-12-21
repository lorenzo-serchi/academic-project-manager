/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.spacemember.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.AbstractDomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util.JsonEventSerialization;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceRoleDto;

@JsonTypeName(SpaceMemberCreatedDto.TYPE)
public final class SpaceMemberCreatedDto extends SpaceMemberEventDto {

  static final String TYPE = "SpaceMemberCreated";
  private final Payload payload;

  @JsonCreator
  public SpaceMemberCreatedDto(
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

  @Override
  public @Nonnull String type() {
    return TYPE;
  }

  public record Payload(
      @Nonnull String spaceId,
      @Nonnull String spaceName,
      @Nonnull SpaceRoleDto role,
      @Nonnull String userId) {}
}
