/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team.dto.TeamEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamEventPublisher;

@Dependent
class DebeziumTeamEventPublisher
    extends AbstractDebeziumDomainEventPublisher<TeamIdExt, TeamEvent, TeamEventDto>
    implements TeamEventPublisher {

  @Inject
  DebeziumTeamEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull TeamEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
