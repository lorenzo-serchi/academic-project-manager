/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.teammember;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.teammember.dto.TeamMemberEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.events.TeamMemberEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.events.TeamMemberEventPublisher;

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
