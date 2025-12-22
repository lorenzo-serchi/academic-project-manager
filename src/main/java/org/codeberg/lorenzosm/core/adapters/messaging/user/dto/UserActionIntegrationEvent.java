/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.user.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.adapters.messaging.JsonEventSerialization;

@JsonTypeName(UserActionIntegrationEvent.TYPE)
public final class UserActionIntegrationEvent extends UserEventDto {

  static final String TYPE = "UserAction";
  private final KeycloakUserDto payload;

  @JsonCreator
  public UserActionIntegrationEvent(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull String aggregateId,
      @Nonnull KeycloakUserDto payload) {
    super(id, timestamp, TYPE, aggregateId, JsonEventSerialization.toJson(payload));
    this.payload = payload;
  }

  @Override
  public @Nonnull KeycloakUserDto payload() {
    return payload;
  }
}
