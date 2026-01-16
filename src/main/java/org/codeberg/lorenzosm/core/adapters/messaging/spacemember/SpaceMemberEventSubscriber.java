/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.spacemember;

import static org.codeberg.lorenzosm.common.adapters.messaging.Aggregates.SPACE_MEMBER;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Produces;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventHandlers;
import org.codeberg.lorenzosm.core.adapters.messaging.spacemember.dto.SpaceMemberCreatedDto;
import org.codeberg.lorenzosm.core.application.services.space.SpaceService;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class SpaceMemberEventSubscriber {

  private static final Logger log = LoggerFactory.getLogger(SpaceMemberEventSubscriber.class);
  private final SpaceService spaceService;

  @Inject
  SpaceMemberEventSubscriber(@Nonnull SpaceService spaceService) {
    this.spaceService = spaceService;
  }

  @Produces
  @ApplicationScoped
  DomainEventHandlers eventHandlers() {
    return DomainEventHandlers.newBuilder()
        .forAggregateType(SPACE_MEMBER)
        .withSubscriberId("SpaceMemberDomainEventSubscriber")
        .onEvent(SpaceMemberCreatedDto.class, this::increaseSpaceMembersCount)
        .build();
  }

  // FIXME: this may drift the count over time... Also, synchronizing on error might do more damage
  //  as there may be other pending events.
  void increaseSpaceMembersCount(@Nonnull SpaceMemberCreatedDto spaceMemberCreated) {
    // try to parse the space id
    final String spaceIdString = spaceMemberCreated.payload().spaceId();
    final SpaceId spaceId;
    try {
      spaceId = SpaceId.of(spaceIdString);
    } catch (InvalidEntityIdException e) {
      log.error(
          "Could not parse space id '{}'. Not increasing space members count.", spaceIdString);
      return;
    }

    // try to increase the space members count
    try {
      spaceService.increaseSpaceMembersCount(spaceId);
    } catch (SpaceNotFoundException e) {
      log.error("Could not find space with id '{}'. Not increasing space members count.", spaceId);
    }
  }

  // TODO: implement decreaseSpaceMembersCount for when a space member leaves the space.
}
