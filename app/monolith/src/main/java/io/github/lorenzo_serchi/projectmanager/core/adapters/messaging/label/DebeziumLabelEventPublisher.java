/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.label;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.label.dto.LabelEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelEventPublisher;

@Dependent
public class DebeziumLabelEventPublisher
    extends AbstractDebeziumDomainEventPublisher<LabelIdExt, LabelEvent, LabelEventDto>
    implements LabelEventPublisher {

  @Inject
  DebeziumLabelEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull LabelEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
