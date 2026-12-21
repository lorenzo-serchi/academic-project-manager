/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;

public interface DomainEventDto {

  @Nonnull
  String id();

  @Nonnull
  Instant timestamp();

  @Nonnull
  String type();

  @Nonnull
  String aggregateId();

  @Nonnull
  String aggregateType();

  @Nullable
  default Object payload() {
    return null;
  }

  @Nullable
  default JsonNode payloadJson() {
    return null;
  }
}
