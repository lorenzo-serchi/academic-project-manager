/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.progressreview;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.core.adapters.messaging.progressreview.event.AssignmentProgressReviewEventDto;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReviewEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReviewId;
import org.codeberg.lorenzosm.core.domain.model.progressreview.events.AssignmentProgressReviewEvent;

@Dependent
class DebeziumAssignmentProgressReviewPublisher
    extends AbstractDebeziumDomainEventPublisher<
        AssignmentProgressReviewId, AssignmentProgressReviewEvent, AssignmentProgressReviewEventDto>
    implements AssignmentProgressReviewEventPublisher {

  @Inject
  DebeziumAssignmentProgressReviewPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull AssignmentProgressReviewEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
