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
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventHandlers;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.util.UserIdUtils;
import org.codeberg.lorenzosm.core.adapters.messaging.spacemember.dto.SpaceMemberCreatedDto;
import org.codeberg.lorenzosm.core.application.dto.inbox.in.CreateUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceRoleDto;
import org.codeberg.lorenzosm.core.application.dto.update.out.payloads.StudentJoinedSpaceUpdatePayloadDto;
import org.codeberg.lorenzosm.core.application.dto.user.in.GetUserQuery;
import org.codeberg.lorenzosm.core.application.mappers.UpdatePayloadMapper;
import org.codeberg.lorenzosm.core.application.services.inbox.InboxService;
import org.codeberg.lorenzosm.core.application.services.space.SpaceService;
import org.codeberg.lorenzosm.core.application.services.user.UserService;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class SpaceMemberEventSubscriber {

  private static final Logger log = LoggerFactory.getLogger(SpaceMemberEventSubscriber.class);
  private final SpaceService spaceService;
  private final InboxService inboxService;
  private final UserService userService;
  private final UserIdUtils userIdUtils;
  private final IdMapper idMapper;
  private final UpdatePayloadMapper updatePayloadMapper;

  @Inject
  SpaceMemberEventSubscriber(
      @Nonnull SpaceService spaceService,
      @Nonnull InboxService inboxService,
      @Nonnull UserService userService,
      @Nonnull UserIdUtils userIdUtils,
      @Nonnull IdMapper idMapper,
      @Nonnull UpdatePayloadMapper updatePayloadMapper) {
    this.spaceService = spaceService;
    this.inboxService = inboxService;
    this.userService = userService;
    this.userIdUtils = userIdUtils;
    this.idMapper = idMapper;
    this.updatePayloadMapper = updatePayloadMapper;
  }

  @Produces
  @ApplicationScoped
  DomainEventHandlers eventHandlers() {
    return DomainEventHandlers.newBuilder()
        .forAggregateType(SPACE_MEMBER)
        .withSubscriberId("SpaceMemberDomainEventSubscriber")
        .onEvent(SpaceMemberCreatedDto.class, this::increaseSpaceMembersCount)
        .onEvent(SpaceMemberCreatedDto.class, this::dispatchToInbox)
        .build();
  }

  // FIXME: this may drift the count over time... Also, synchronizing on error might do more damage
  //  as there may be other pending events.
  void increaseSpaceMembersCount(@Nonnull SpaceMemberCreatedDto spaceMemberCreated) {
    final SpaceId spaceId =
        idMapper.toDomainThrowingOnInvalid(
            spaceMemberCreated.payload().spaceId(), SpaceId::of, SpaceNotFoundException::new);

    // try to increase the space members count
    try {
      spaceService.increaseSpaceMembersCount(spaceId);
    } catch (SpaceNotFoundException e) {
      log.error("Could not find space with id '{}'. Not increasing space members count.", spaceId);
    }
  }

  void dispatchToInbox(@Nonnull SpaceMemberCreatedDto spaceMemberCreated) {
    if (spaceMemberCreated.payload().role() != SpaceRoleDto.ORGANIZER) {
      final SpaceId spaceId =
          idMapper.toDomainThrowingOnInvalid(
              spaceMemberCreated.payload().spaceId(), SpaceId::of, SpaceNotFoundException::new);
      final UserId organizerUserId = userIdUtils.getForOrganizerOfSpace(spaceId);

      final UserId spaceMemberUserId =
          idMapper.toDomainThrowingOnInvalid(
              spaceMemberCreated.payload().userId(), UserId::of, UserNotFoundException::new);

      final String payload =
          updatePayloadMapper.toDomain(
              StudentJoinedSpaceUpdatePayloadDto.newBuilder()
                  .student(userService.getUserSummary(new GetUserQuery(spaceMemberUserId)))
                  .spaceMemberId(spaceMemberCreated.aggregateId())
                  .role(spaceMemberCreated.payload().role())
                  .spaceName(spaceMemberCreated.payload().spaceName())
                  .spaceId(spaceId.asString())
                  .build());

      final var createUpdateCmd =
          CreateUpdateCommand.newBuilder()
              .updateType(UpdateType.STUDENT_JOINED_SPACE)
              .payload(payload)
              .targetUserId(organizerUserId)
              .createdAt(spaceMemberCreated.timestamp())
              .build();
      inboxService.addUpdate(createUpdateCmd);
    }
  }

  // TODO: implement decreaseSpaceMembersCount for when a space member leaves the space.
}
