/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.teammember;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.teammember.dto.TeamMemberEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events.TeamMemberEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events.TeamMemberEventPublisher;

@Dependent
public class DebeziumTeamMemberEventPublisher
    extends AbstractDebeziumDomainEventPublisher<
        TeamMemberIdExt, TeamMemberEvent, TeamMemberEventDto>
    implements TeamMemberEventPublisher {

  @Inject
  DebeziumTeamMemberEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull TeamMemberEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
