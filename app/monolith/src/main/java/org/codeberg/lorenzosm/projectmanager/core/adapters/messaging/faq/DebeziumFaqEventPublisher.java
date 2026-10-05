/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.faq;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.faq.dto.FaqEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqEventPublisher;

@Dependent
public class DebeziumFaqEventPublisher
    extends AbstractDebeziumDomainEventPublisher<FaqIdExt, FaqEvent, FaqEventDto>
    implements FaqEventPublisher {

  @Inject
  DebeziumFaqEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull FaqEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
