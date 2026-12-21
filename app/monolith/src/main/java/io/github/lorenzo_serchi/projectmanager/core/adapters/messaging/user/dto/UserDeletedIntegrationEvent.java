/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.user.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;

@JsonTypeName(UserDeletedIntegrationEvent.TYPE)
public final class UserDeletedIntegrationEvent extends UserEventDto {

  static final String TYPE = "UserDeleted";

  @JsonCreator
  public UserDeletedIntegrationEvent(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull String aggregateId) {
    super(id, timestamp, TYPE, aggregateId, null);
  }
}
