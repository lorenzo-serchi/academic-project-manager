/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.announcement.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.adapters.messaging.JsonEventSerialization;

@JsonTypeName(AnnouncementCreatedDto.TYPE)
public final class AnnouncementCreatedDto extends AnnouncementEventDto {

  static final String TYPE = "AnnouncementCreated";
  private final Payload payload;

  @JsonCreator
  public AnnouncementCreatedDto(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull String aggregateId,
      @Nonnull Payload payload) {
    super(id, timestamp, TYPE, aggregateId, JsonEventSerialization.toJson(payload));
    this.payload = payload;
  }

  public @Nonnull Payload payload() {
    return payload;
  }

  public record Payload(
      @Nonnull String title, @Nonnull String spaceId, @Nonnull String spaceName) {}
}
