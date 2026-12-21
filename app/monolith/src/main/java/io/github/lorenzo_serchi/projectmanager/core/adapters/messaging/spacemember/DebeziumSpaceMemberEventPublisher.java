/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.spacemember;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.spacemember.dto.SpaceMemberEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events.SpaceMemberEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events.SpaceMemberEventPublisher;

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
