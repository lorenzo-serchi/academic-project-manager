/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.progressreview;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.progressreview.event.AssignmentProgressReviewEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.events.AssignmentProgressReviewEvent;

@Dependent
class DebeziumAssignmentProgressReviewPublisher
    extends AbstractDebeziumDomainEventPublisher<
        AssignmentProgressReviewIdExt,
        AssignmentProgressReviewEvent,
        AssignmentProgressReviewEventDto>
    implements AssignmentProgressReviewEventPublisher {

  @Inject
  DebeziumAssignmentProgressReviewPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull AssignmentProgressReviewEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
