/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.teammember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util.EventMapperUtils;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.teammember.dto.TeamMemberCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.teammember.dto.TeamMemberCreatedDto.Payload;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.teammember.dto.TeamMemberEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.teammember.dto.TeamMemberPublishingConsentChangedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.teammember.dto.TeamMemberTombstonedDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events.TeamMemberCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events.TeamMemberEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events.TeamMemberPublishingConsentChanged;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.events.TeamMemberTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class TeamMemberEventMapper
    implements DomainEventMapper<TeamMemberIdExt, TeamMemberEvent, TeamMemberEventDto> {

  private final EventMapperUtils eventMapperUtils;

  @Inject
  TeamMemberEventMapper(@Nonnull EventMapperUtils eventMapperUtils) {
    this.eventMapperUtils = eventMapperUtils;
  }

  @Override
  public @Nonnull TeamMemberEventDto toDto(@Nonnull TeamMemberEvent event) {
    return switch (event) {
      case TeamMemberCreated teamMemberCreated -> serializeEvent(teamMemberCreated);
      case TeamMemberTombstoned teamMemberTombstoned -> serializeEvent(teamMemberTombstoned);
      case TeamMemberPublishingConsentChanged teamMemberPublishingConsentChanged ->
          serializeEvent(teamMemberPublishingConsentChanged);
    };
  }

  private @Nonnull TeamMemberCreatedDto serializeEvent(
      @Nonnull TeamMemberCreated teamMemberCreated) {
    return new TeamMemberCreatedDto(
        teamMemberCreated.id(),
        teamMemberCreated.timestamp(),
        teamMemberCreated.aggregateId().toString(),
        new Payload(teamMemberCreated.userId().toString()));
  }

  public @Nonnull TeamMemberCreated toDomain(@Nonnull TeamMemberCreatedDto e) {
    return new TeamMemberCreated(
        e.id(),
        e.timestamp(),
        eventMapperUtils.deserializeAggregateId(e.aggregateId(), TeamMemberIdExt::of, e),
        eventMapperUtils.deserializeField(
            e.payload().userId(), UserIdExt::of, Payload.USER_ID_KEY, e));
  }

  private @Nonnull TeamMemberTombstonedDto serializeEvent(
      @Nonnull TeamMemberTombstoned teamMemberTombstoned) {
    return new TeamMemberTombstonedDto(
        teamMemberTombstoned.id(),
        teamMemberTombstoned.timestamp(),
        teamMemberTombstoned.aggregateId().toString(),
        new TeamMemberTombstonedDto.Payload(teamMemberTombstoned.userId().toString()));
  }

  public @Nonnull TeamMemberTombstoned toDomain(@Nonnull TeamMemberTombstonedDto e) {
    return new TeamMemberTombstoned(
        e.id(),
        e.timestamp(),
        eventMapperUtils.deserializeAggregateId(e.aggregateId(), TeamMemberIdExt::of, e),
        eventMapperUtils.deserializeField(
            e.payload().userId(), UserIdExt::of, TeamMemberTombstonedDto.Payload.USER_ID_KEY, e));
  }

  private @Nonnull TeamMemberPublishingConsentChangedDto serializeEvent(
      @Nonnull TeamMemberPublishingConsentChanged teamMemberPublishingConsentChanged) {
    return new TeamMemberPublishingConsentChangedDto(
        teamMemberPublishingConsentChanged.id(),
        teamMemberPublishingConsentChanged.timestamp(),
        teamMemberPublishingConsentChanged.aggregateId().toString(),
        new TeamMemberPublishingConsentChangedDto.Payload(
            teamMemberPublishingConsentChanged.publishingConsent()));
  }
}
