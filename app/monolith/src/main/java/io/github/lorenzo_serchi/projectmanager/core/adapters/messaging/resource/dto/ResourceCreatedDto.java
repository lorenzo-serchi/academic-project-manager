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

@JsonTypeName(ResourceCreatedDto.TYPE)
public final class ResourceCreatedDto extends ResourceEventDto {

  static final String TYPE = "ResourceCreated";
  private final Payload payload;

  @JsonCreator
  public ResourceCreatedDto(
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
      @JsonProperty(PARENT_ID_KEY) @Nullable String parentId,
      @JsonProperty(NAME_KEY) @Nonnull String name,
      @JsonProperty(ACTOR_USER_ID_KEY) @Nonnull String actorUserId) {

    public static final String PARENT_ID_KEY = "parentId";
    public static final String NAME_KEY = "name";

    public Payload {
      Objects.requireNonNull(name);
      Objects.requireNonNull(actorUserId);
    }
  }
}
