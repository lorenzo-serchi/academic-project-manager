/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.AbstractDomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util.JsonEventSerialization;

@JsonTypeName(ResourceDeletedDto.TYPE)
public final class ResourceArchivedDto extends ResourceEventDto {

  static final String TYPE = "ResourceArchived";
  private final Payload payload;

  @JsonCreator
  public ResourceArchivedDto(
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
      @JsonProperty(OLD_PARENT_ID_KEY) @Nonnull String oldParentId,
      @JsonProperty(OLD_NAME_KEY) @Nonnull String oldName,
      @JsonProperty(TRASH_ID_KEY) @Nonnull String trashId,
      @JsonProperty(NAME_IN_TRASH_KEY) @Nonnull String nameInTrash,
      @JsonProperty(ACTOR_USER_ID_KEY) @Nonnull String actorUserId) {
    public static final String OLD_PARENT_ID_KEY = "oldParentId";
    public static final String OLD_NAME_KEY = "oldName";
    public static final String TRASH_ID_KEY = "trashId";
    public static final String NAME_IN_TRASH_KEY = "nameInTrash";

    public Payload {
      Objects.requireNonNull(oldParentId);
      Objects.requireNonNull(oldName);
      Objects.requireNonNull(trashId);
      Objects.requireNonNull(nameInTrash);
      Objects.requireNonNull(actorUserId);
    }
  }
}
