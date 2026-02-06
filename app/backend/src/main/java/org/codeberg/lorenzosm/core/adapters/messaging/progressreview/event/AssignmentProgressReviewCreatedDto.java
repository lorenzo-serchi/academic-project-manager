/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.progressreview.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.adapters.messaging.JsonEventSerialization;

@JsonTypeName(AssignmentProgressReviewCreatedDto.TYPE)
public final class AssignmentProgressReviewCreatedDto extends AssignmentProgressReviewEventDto {

  static final String TYPE = "AssignmentProgressReviewCreated";
  private final Payload payload;

  @JsonCreator
  public AssignmentProgressReviewCreatedDto(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull String aggregateId,
      @Nonnull Payload payload) {
    super(id, timestamp, TYPE, aggregateId, JsonEventSerialization.toJson(payload));
    this.payload = payload;
  }

  public @Nonnull Payload payload() {
    return payload;
  }

  public record Payload(@Nonnull String assignmentId, byte progress) {}
}
