/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.AbstractDomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util.JsonEventSerialization;

@JsonTypeName(ResourceMovedDto.TYPE)
public final class ResourceMovedDto extends ResourceEventDto {

  static final String TYPE = "ResourceMoved";
  private final Payload payload;

  @JsonCreator
  public ResourceMovedDto(
      @Nonnull String id,
      @JsonProperty(AbstractDomainEventDto.AGGREGATE_ID_KEY) @Nonnull String aggregateId,
      @Nonnull Instant timestamp,
      @Nonnull Payload payload) {
    super(id, timestamp, TYPE, aggregateId, JsonEventSerialization.toJson(payload));
    this.payload = payload;
  }

  @Override
  public @Nonnull Payload payload() {
    return payload;
  }

  public record Payload(
      @JsonProperty(OLD_PARENT_ID_KEY) @Nullable String oldParentId,
      @JsonProperty(OLD_NAME_KEY) @Nonnull String oldName,
      @JsonProperty(NEW_PARENT_ID_KEY) @Nullable String newParentId,
      @JsonProperty(NEW_NAME_KEY) @Nonnull String newName,
      @JsonProperty(ACTOR_USER_ID_KEY) @Nonnull String actorUserId) {

    public static final String OLD_PARENT_ID_KEY = "oldParentId";
    public static final String OLD_NAME_KEY = "oldName";
    public static final String NEW_PARENT_ID_KEY = "newParentId";
    public static final String NEW_NAME_KEY = "newName";

    public Payload {
      Objects.requireNonNull(oldName);
      Objects.requireNonNull(newName);
      Objects.requireNonNull(actorUserId);
    }
  }
}
