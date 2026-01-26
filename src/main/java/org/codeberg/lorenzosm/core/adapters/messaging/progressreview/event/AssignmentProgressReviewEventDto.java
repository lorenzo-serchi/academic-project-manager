/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.progressreview.event;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.adapters.messaging.Aggregates;
import org.codeberg.lorenzosm.common.adapters.messaging.dto.AbstractDomainEventDto;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
public abstract sealed class AssignmentProgressReviewEventDto extends AbstractDomainEventDto
    permits AssignmentProgressReviewCreatedDto {

  private static final String AGGREGATE_TYPE = Aggregates.ASSIGNMENT_PROGRESS_REVIEW;

  protected AssignmentProgressReviewEventDto(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull String aggregateId,
      @Nonnull String aggregateType,
      @Nullable JsonNode payloadJson) {
    super(id, timestamp, AGGREGATE_TYPE, aggregateId, aggregateType, payloadJson);
  }
}
