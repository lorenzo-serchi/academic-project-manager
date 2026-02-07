/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.team;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Produces;
import org.codeberg.lorenzosm.common.adapters.messaging.Aggregates;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventHandlers;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.util.UserIdUtils;
import org.codeberg.lorenzosm.core.adapters.messaging.team.dto.TeamVerifiedDto;
import org.codeberg.lorenzosm.core.application.dto.inbox.in.CreateUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.update.out.StatusUpdatePayloadDto;
import org.codeberg.lorenzosm.core.application.dto.update.out.UpdateTargetType;
import org.codeberg.lorenzosm.core.application.mappers.UpdatePayloadMapper;
import org.codeberg.lorenzosm.core.application.services.inbox.InboxService;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;

public class TeamEventSubscriber {

  private final IdMapper idMapper;
  private final UserIdUtils userIdUtils;
  private final InboxService inboxService;
  private final UpdatePayloadMapper updatePayloadMapper;

  TeamEventSubscriber(
      @Nonnull IdMapper idMapper,
      @Nonnull UserIdUtils userIdUtils,
      @Nonnull InboxService inboxService,
      @Nonnull UpdatePayloadMapper updatePayloadMapper) {
    this.idMapper = idMapper;
    this.userIdUtils = userIdUtils;
    this.inboxService = inboxService;
    this.updatePayloadMapper = updatePayloadMapper;
  }

  @Produces
  @ApplicationScoped
  DomainEventHandlers eventHandlers() {
    return DomainEventHandlers.newBuilder()
        .forAggregateType(Aggregates.TEAM)
        .withSubscriberId("TeamDomainEventSubscriber")
        .onEvent(TeamVerifiedDto.class, this::dispatchToInbox)
        .build();
  }

  void dispatchToInbox(@Nonnull TeamVerifiedDto teamVerified) {
    final TeamId teamId =
        idMapper.toDomainThrowingOnInvalid(
            teamVerified.aggregateId(), TeamId::of, TeamNotFoundException::new);

    final String payload =
        updatePayloadMapper.toDomain(
            StatusUpdatePayloadDto.newBuilder()
                .targetId(teamVerified.aggregateId())
                .targetType(UpdateTargetType.TEAM)
                .build());

    final var createUpdateCmd =
        CreateUpdateCommand.newBuilder()
            .updateType(UpdateType.TEAM_VERIFIED)
            .payload(payload)
            .targetUserIds(userIdUtils.getForTeamMembers(teamId))
            .createdAt(teamVerified.timestamp())
            .build();
    inboxService.addUpdate(createUpdateCmd);
  }
}
