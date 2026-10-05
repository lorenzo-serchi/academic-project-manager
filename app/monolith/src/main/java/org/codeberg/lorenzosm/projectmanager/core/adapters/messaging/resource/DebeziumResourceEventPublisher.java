/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.resource;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.resource.dto.ResourceEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events.ResourceEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events.ResourceEventPublisher;

@Dependent
public class DebeziumResourceEventPublisher
    extends AbstractDebeziumDomainEventPublisher<ResourceIdExt, ResourceEvent, ResourceEventDto>
    implements ResourceEventPublisher {

  @Inject
  DebeziumResourceEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull ResourceEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
