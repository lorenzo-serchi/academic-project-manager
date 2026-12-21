/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto;

import com.fasterxml.jackson.databind.JsonNode;
import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import java.time.Instant;

/** Wrapper for an event to be exported to the Outbox table. */
public class OutboxEvent implements ExportedEvent<String, JsonNode> {

  private final String aggregateType;
  private final String aggregateId;
  private final String type;
  private final Instant timestamp;
  private final JsonNode payload;

  public OutboxEvent(@Nonnull DomainEventDto event) {
    this.aggregateId = event.aggregateId();
    this.aggregateType = event.aggregateType();
    this.type = event.type();
    this.timestamp = event.timestamp();
    this.payload = event.payloadJson();
  }

  @Override
  public String getAggregateId() {
    return aggregateId;
  }

  @Override
  public String getAggregateType() {
    return aggregateType;
  }

  @Override
  public String getType() {
    return type;
  }

  @Override
  public Instant getTimestamp() {
    return timestamp;
  }

  @Override
  public JsonNode getPayload() {
    return payload;
  }
}
