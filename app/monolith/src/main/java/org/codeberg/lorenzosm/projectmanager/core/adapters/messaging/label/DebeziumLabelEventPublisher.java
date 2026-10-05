/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.label;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.label.dto.LabelEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.events.LabelEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.events.LabelEventPublisher;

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
