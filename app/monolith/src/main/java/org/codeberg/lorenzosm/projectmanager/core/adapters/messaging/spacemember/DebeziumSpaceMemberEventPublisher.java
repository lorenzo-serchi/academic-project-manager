/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.spacemember;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.spacemember.dto.SpaceMemberEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.events.SpaceMemberEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.events.SpaceMemberEventPublisher;

@Dependent
class DebeziumSpaceMemberEventPublisher
    extends AbstractDebeziumDomainEventPublisher<
        SpaceMemberIdExt, SpaceMemberEvent, SpaceMemberEventDto>
    implements SpaceMemberEventPublisher {

  @Inject
  DebeziumSpaceMemberEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull SpaceMemberEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
