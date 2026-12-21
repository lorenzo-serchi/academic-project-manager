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

@JsonTypeName(ResourceRenamedDto.TYPE)
public final class ResourceRenamedDto extends ResourceEventDto {

  static final String TYPE = "ResourceRenamed";
  private final Payload payload;

  @JsonCreator
  public ResourceRenamedDto(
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
      @JsonProperty(OLD_NAME_KEY) @Nonnull String oldName,
      @JsonProperty(NEW_NAME_KEY) @Nonnull String newName,
      @JsonProperty(ACTOR_USER_ID_KEY) @Nonnull String actorUserId) {

    public static final String PARENT_ID_KEY = "parentId";
    public static final String OLD_NAME_KEY = "oldName";
    public static final String NEW_NAME_KEY = "newName";

    public Payload {
      Objects.requireNonNull(oldName);
      Objects.requireNonNull(newName);
    }
  }
}
