/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.team;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.core.adapters.messaging.team.dto.TeamAssignedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.team.dto.TeamAssignedDto.Payload;
import org.codeberg.lorenzosm.core.adapters.messaging.team.dto.TeamCreatedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.team.dto.TeamDiscoverabilityChangedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.team.dto.TeamEventDto;
import org.codeberg.lorenzosm.core.adapters.messaging.team.dto.TeamMemberCreatedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.team.dto.TeamMemberDeletedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.team.dto.TeamVerifiedDto;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.events.TeamAssigned;
import org.codeberg.lorenzosm.core.domain.model.team.events.TeamCreated;
import org.codeberg.lorenzosm.core.domain.model.team.events.TeamDiscoverabilityChanged;
import org.codeberg.lorenzosm.core.domain.model.team.events.TeamEvent;
import org.codeberg.lorenzosm.core.domain.model.team.events.TeamMemberCreated;
import org.codeberg.lorenzosm.core.domain.model.team.events.TeamMemberDeleted;
import org.codeberg.lorenzosm.core.domain.model.team.events.TeamVerified;

@Dependent
public class TeamEventMapper implements DomainEventMapper<TeamId, TeamEvent, TeamEventDto> {

  @Override
  public @Nonnull TeamEventDto toDto(@Nonnull TeamEvent event) {
    return switch (event) {
      case TeamCreated teamCreated -> serializeEvent(teamCreated);
      case TeamAssigned teamAssigned -> serializeEvent(teamAssigned);
      case TeamDiscoverabilityChanged teamDiscoverabilityChanged ->
          serializeEvent(teamDiscoverabilityChanged);
      case TeamMemberCreated teamMemberCreated -> serializeEvent(teamMemberCreated);
      case TeamMemberDeleted teamMemberDeleted -> serializeEvent(teamMemberDeleted);
      case TeamVerified teamVerified -> serializeEvent(teamVerified);
    };
  }

  private @Nonnull TeamCreatedDto serializeEvent(@Nonnull TeamCreated teamAssigned) {
    final var payload = new TeamCreatedDto.Payload(teamAssigned.spaceId().asString());
    return new TeamCreatedDto(
        teamAssigned.id(),
        teamAssigned.timestamp(),
        teamAssigned.aggregateId().asString(),
        payload);
  }

  private @Nonnull TeamAssignedDto serializeEvent(@Nonnull TeamAssigned teamAssigned) {
    final var payload = new Payload(teamAssigned.taskId().asString());
    return new TeamAssignedDto(
        teamAssigned.id(),
        teamAssigned.timestamp(),
        teamAssigned.aggregateId().asString(),
        payload);
  }

  private @Nonnull TeamDiscoverabilityChangedDto serializeEvent(
      @Nonnull TeamDiscoverabilityChanged teamDiscoverabilityChanged) {
    final var payload =
        new TeamDiscoverabilityChangedDto.Payload(teamDiscoverabilityChanged.getDiscoverable());
    return new TeamDiscoverabilityChangedDto(
        teamDiscoverabilityChanged.id(),
        teamDiscoverabilityChanged.timestamp(),
        teamDiscoverabilityChanged.aggregateId().asString(),
        payload);
  }

  private @Nonnull TeamMemberCreatedDto serializeEvent(
      @Nonnull TeamMemberCreated teamMemberCreated) {
    final var payload = new TeamMemberCreatedDto.Payload(teamMemberCreated.userId().asString());
    return new TeamMemberCreatedDto(
        teamMemberCreated.id(),
        teamMemberCreated.timestamp(),
        teamMemberCreated.aggregateId().asString(),
        payload);
  }

  private @Nonnull TeamMemberDeletedDto serializeEvent(
      @Nonnull TeamMemberDeleted teamMemberDeleted) {
    final var payload = new TeamMemberDeletedDto.Payload(teamMemberDeleted.userId().asString());
    return new TeamMemberDeletedDto(
        teamMemberDeleted.id(),
        teamMemberDeleted.timestamp(),
        teamMemberDeleted.aggregateId().asString(),
        payload);
  }

  private @Nonnull TeamVerifiedDto serializeEvent(@Nonnull TeamVerified teamVerified) {
    final var payload = new TeamVerifiedDto.Payload(teamVerified.teamLeaderUserId().asString());
    return new TeamVerifiedDto(
        teamVerified.id(),
        teamVerified.timestamp(),
        teamVerified.aggregateId().asString(),
        payload);
  }
}
