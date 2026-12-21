/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util.EventMapperUtils;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team.dto.TeamCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team.dto.TeamCreatedDto.Payload;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team.dto.TeamDiscoverabilityChangedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team.dto.TeamEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team.dto.TeamTombstonedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team.dto.TeamVerifiedDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.TeamStatusMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamDiscoverabilityChanged;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamVerified;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class TeamEventMapper implements DomainEventMapper<TeamIdExt, TeamEvent, TeamEventDto> {

  private final TeamStatusMapper teamStatusMapper;
  private final EventMapperUtils eventMapperUtils;

  @Inject
  TeamEventMapper(
      @Nonnull TeamStatusMapper teamStatusMapper, @Nonnull EventMapperUtils eventMapperUtils) {
    this.teamStatusMapper = teamStatusMapper;
    this.eventMapperUtils = eventMapperUtils;
  }

  @Override
  public @Nonnull TeamEventDto toDto(@Nonnull TeamEvent event) {
    return switch (event) {
      case TeamCreated teamCreated -> serializeEvent(teamCreated);
      case TeamDiscoverabilityChanged teamDiscoverabilityChanged ->
          serializeEvent(teamDiscoverabilityChanged);
      case TeamVerified teamVerified -> serializeEvent(teamVerified);
      case TeamTombstoned teamTombstoned -> serializeEvent(teamTombstoned);
    };
  }

  private @Nonnull TeamCreatedDto serializeEvent(@Nonnull TeamCreated teamCreated) {
    return new TeamCreatedDto(
        teamCreated.id(),
        teamCreated.timestamp(),
        teamCreated.aggregateId().toString(),
        new Payload(teamCreated.spaceId().toString(), teamCreated.verified()));
  }

  public @Nonnull TeamCreated toDomain(@Nonnull TeamCreatedDto eventDto) {
    final var p = eventDto.payload();
    return new TeamCreated(
        eventDto.id(),
        eventDto.timestamp(),
        eventMapperUtils.deserializeAggregateId(eventDto.aggregateId(), TeamIdExt::of, eventDto),
        eventMapperUtils.deserializeField(
            p.spaceId(), SpaceIdExt::of, Payload.SPACE_ID_KEY, eventDto),
        eventDto.payload().verified());
  }

  private @Nonnull TeamDiscoverabilityChangedDto serializeEvent(
      @Nonnull TeamDiscoverabilityChanged teamDiscoverabilityChanged) {
    return new TeamDiscoverabilityChangedDto(
        teamDiscoverabilityChanged.id(),
        teamDiscoverabilityChanged.timestamp(),
        teamDiscoverabilityChanged.aggregateId().toString(),
        new TeamDiscoverabilityChangedDto.Payload(teamDiscoverabilityChanged.getDiscoverable()));
  }

  private @Nonnull TeamDiscoverabilityChanged toDomain(@Nonnull TeamDiscoverabilityChangedDto e) {
    final var p = e.payload();
    return new TeamDiscoverabilityChanged(
        e.id(),
        e.timestamp(),
        eventMapperUtils.deserializeAggregateId(e.aggregateId(), TeamIdExt::of, e),
        p.discoverable());
  }

  private @Nonnull TeamVerifiedDto serializeEvent(@Nonnull TeamVerified teamVerified) {
    return new TeamVerifiedDto(
        teamVerified.id(),
        teamVerified.timestamp(),
        teamVerified.aggregateId().toString(),
        new TeamVerifiedDto.Payload(teamVerified.teamLeaderUserId().toString()));
  }

  public @Nonnull TeamVerified toDomain(@Nonnull TeamVerifiedDto e) {
    return new TeamVerified(
        e.id(),
        e.timestamp(),
        eventMapperUtils.deserializeAggregateId(e.aggregateId(), TeamIdExt::of, e),
        eventMapperUtils.deserializeField(
            e.payload().teamLeaderUserId(),
            UserIdExt::of,
            TeamVerifiedDto.Payload.TEAM_LEADER_USER_ID_KEY,
            e));
  }

  private @Nonnull TeamTombstonedDto serializeEvent(@Nonnull TeamTombstoned teamTombstoned) {
    return new TeamTombstonedDto(
        teamTombstoned.id(),
        teamTombstoned.timestamp(),
        teamTombstoned.aggregateId().toString(),
        new TeamTombstonedDto.Payload(teamStatusMapper.toAppDto(teamTombstoned.status())));
  }
}
