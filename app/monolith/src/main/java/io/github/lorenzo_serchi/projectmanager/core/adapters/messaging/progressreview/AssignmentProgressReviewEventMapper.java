/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.progressreview;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.progressreview.event.AssignmentProgressReviewCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.progressreview.event.AssignmentProgressReviewEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.events.AssignmentProgressReviewEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.events.AssignmentProgressReviewed;

@ApplicationScoped
public class AssignmentProgressReviewEventMapper
    implements DomainEventMapper<
        AssignmentProgressReviewIdExt,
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
    return new AssignmentProgressReviewCreatedDto(
        reviewCreated.id(),
        reviewCreated.timestamp(),
        reviewCreated.aggregateId().toString(),
        new AssignmentProgressReviewCreatedDto.Payload(
            reviewCreated.getAssignmentId().toString(),
            reviewCreated.getProgress().getPercentage()));
  }
}
