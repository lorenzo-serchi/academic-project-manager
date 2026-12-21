/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.faq;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.faq.dto.FaqEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.FaqEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.FaqEventPublisher;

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
