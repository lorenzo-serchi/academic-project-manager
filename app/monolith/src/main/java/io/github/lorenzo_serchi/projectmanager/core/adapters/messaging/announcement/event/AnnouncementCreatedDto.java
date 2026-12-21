/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.announcement.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.AbstractDomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util.JsonEventSerialization;

@JsonTypeName(AnnouncementCreatedDto.TYPE)
public final class AnnouncementCreatedDto extends AnnouncementEventDto {

  static final String TYPE = "AnnouncementCreated";
  private final Payload payload;

  @JsonCreator
  public AnnouncementCreatedDto(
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

  public record Payload(
      @Nonnull String title, @Nonnull String spaceId, @Nonnull String spaceName) {}
}
