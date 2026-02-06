/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.user.dto;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.messaging.Aggregates;
import org.codeberg.lorenzosm.common.adapters.messaging.dto.AbstractDomainEventDto;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
public abstract sealed class UserEventDto extends AbstractDomainEventDto
    permits UserActionIntegrationEvent,
        UserCreatedIntegrationEvent,
        UserDeletedIntegrationEvent,
        UserUpdatedIntegrationEvent {

  private static final String AGGREGATE_TYPE = Aggregates.USER;

  protected UserEventDto(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull String type,
      @Nonnull String aggregateId,
      @Nullable JsonNode payloadJson) {
    super(id, timestamp, type, aggregateId, AGGREGATE_TYPE, payloadJson);
  }

  public record KeycloakUserDto(
      String id,
      String firstName,
      String lastName,
      String email,
      boolean emailVerified,
      String username,
      boolean enabled,
      Set<String> realmRoles,
      Instant createdAt) {}
}
