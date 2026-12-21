/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;

public abstract class AbstractDomainEventDto implements DomainEventDto {

  public static final String AGGREGATE_ID_KEY = "aggregateId";

  private final String id;
  private final Instant timestamp;
  private final String type;
  private final String aggregateId;
  private final String aggregateType;
  private final JsonNode payloadJson;

  protected AbstractDomainEventDto(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull String type,
      @JsonProperty(AbstractDomainEventDto.AGGREGATE_ID_KEY) @Nonnull String aggregateId,
      @Nonnull String aggregateType,
      @Nullable JsonNode payloadJson) {
    this.id = id;
    this.timestamp = timestamp;
    this.type = type;
    this.aggregateId = aggregateId;
    this.aggregateType = aggregateType;
    this.payloadJson = payloadJson;
  }

  @Override
  public @Nonnull String id() {
    return id;
  }

  @Override
  public @Nonnull Instant timestamp() {
    return timestamp;
  }

  @Override
  public @Nonnull String type() {
    return type;
  }

  @Override
  public @Nonnull String aggregateId() {
    return aggregateId;
  }

  @Override
  public @Nonnull String aggregateType() {
    return aggregateType;
  }

  @Override
  public @Nullable JsonNode payloadJson() {
    return payloadJson;
  }
}
