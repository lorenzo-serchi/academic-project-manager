/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.AbstractDomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util.AggregateType;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
public abstract sealed class RequestEventDto extends AbstractDomainEventDto
    permits AssignmentProgressReviewRequestedDto,
        RequestAcceptedDto,
        RequestCancelledDto,
        RequestDeniedDto,
        TaskAssignmentRequestedDto,
        TeamJoinRequestedDto,
        TeamVerificationRequestedDto {

  private static final String AGGREGATE_TYPE = AggregateType.REQUEST;

  RequestEventDto(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull String type,
      @Nonnull String aggregateId,
      @Nullable JsonNode payloadJson) {
    super(id, timestamp, type, aggregateId, AGGREGATE_TYPE, payloadJson);
  }

  @Override
  public abstract @Nonnull RequestEventPayloadDto payload();
}
