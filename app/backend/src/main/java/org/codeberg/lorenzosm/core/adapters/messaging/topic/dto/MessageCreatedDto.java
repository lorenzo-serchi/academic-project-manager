/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.topic.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.adapters.messaging.JsonEventSerialization;

@JsonTypeName(MessageCreatedDto.TYPE)
public final class MessageCreatedDto extends TopicEventDto {

  static final String TYPE = "MessageCreated";
  private final Payload payload;

  @JsonCreator
  public MessageCreatedDto(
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
      @Nullable String parentMessageId, @Nonnull String messageText, @Nonnull String userId) {}
}
