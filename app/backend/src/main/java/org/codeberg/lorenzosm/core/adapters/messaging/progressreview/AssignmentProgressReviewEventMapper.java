/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.progressreview;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.core.adapters.messaging.progressreview.event.AssignmentProgressReviewCreatedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.progressreview.event.AssignmentProgressReviewEventDto;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReviewId;
import org.codeberg.lorenzosm.core.domain.model.progressreview.events.AssignmentProgressReviewEvent;
import org.codeberg.lorenzosm.core.domain.model.progressreview.events.AssignmentProgressReviewed;

@Dependent
public class AssignmentProgressReviewEventMapper
    implements DomainEventMapper<
        AssignmentProgressReviewId,
        AssignmentProgressReviewEvent,
        AssignmentProgressReviewEventDto> {

  @Override
  public @Nonnull AssignmentProgressReviewEventDto toDto(
      @Nonnull AssignmentProgressReviewEvent event) {
    return switch (event) {
      case AssignmentProgressReviewed assignmentProgressReviewed ->
          serializeEvent(assignmentProgressReviewed);
    };
  }

  private @Nonnull AssignmentProgressReviewCreatedDto serializeEvent(
      @Nonnull AssignmentProgressReviewed reviewCreated) {
    final var payload =
        new AssignmentProgressReviewCreatedDto.Payload(
            reviewCreated.getAssignmentId().asString(),
            reviewCreated.getProgress().getPercentage());
    return new AssignmentProgressReviewCreatedDto(
        reviewCreated.id(),
        reviewCreated.timestamp(),
        reviewCreated.aggregateId().asString(),
        payload);
  }
}
