/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.spacemember;

class SpaceMemberEventSubscriber {

  // TODO [messaging] align this old commented code

  //  private final InboxService inboxService;
  //  private final UserService userService;
  //  private final UserIdUtils userIdUtils;
  //  private final IdMapper idMapper;
  //  private final UpdatePayloadMapper updatePayloadMapper;
  //
  //  @Inject
  //  SpaceMemberEventSubscriber(
  //      @Nonnull InboxService inboxService,
  //      @Nonnull UserService userService,
  //      @Nonnull UserIdUtils userIdUtils,
  //      @Nonnull IdMapper idMapper,
  //      @Nonnull UpdatePayloadMapper updatePayloadMapper) {
  //    this.inboxService = inboxService;
  //    this.userService = userService;
  //    this.userIdUtils = userIdUtils;
  //    this.idMapper = idMapper;
  //    this.updatePayloadMapper = updatePayloadMapper;
  //  }
  //
  //  @Produces
  //  @ApplicationScoped
  //  DomainEventHandlers eventHandlers() {
  //    return DomainEventHandlers.newBuilder()
  //        .forAggregateType(SPACE_MEMBER)
  //        .withSubscriberId("SpaceMemberDomainEventSubscriber")
  //        .onEvent(SpaceMemberCreatedDto.class, this::dispatchToInbox)
  //        .build();
  //  }
  //
  //  void dispatchToInbox(@Nonnull SpaceMemberCreatedDto spaceMemberCreated) {
  //    if (spaceMemberCreated.payload().role() != SpaceRoleDto.ORGANIZER) {
  //      final SpaceId spaceId =
  //          idMapper.toDomainThrowingOnInvalid(
  //              spaceMemberCreated.payload().spaceId(), SpaceId::of, SpaceException::ofNotFound);
  //      final UserId organizerUserId = userIdUtils.getForOrganizerOfSpace(spaceId);
  //
  //      final UserId spaceMemberUserId =
  //          idMapper.toDomainThrowingOnInvalid(
  //              spaceMemberCreated.payload().userId(), UserId::of, UserException::ofNotFound);
  //
  //      final String payload =
  //          updatePayloadMapper.toDomain(
  //              StudentJoinedSpaceUpdatePayloadDto.newBuilder()
  //                  .student(userService.getUserSummary(new UserFetchQuery(spaceMemberUserId)))
  //                  .spaceMemberId(spaceMemberCreated.aggregateId())
  //                  .role(spaceMemberCreated.payload().role())
  //                  .spaceName(spaceMemberCreated.payload().spaceName())
  //                  .spaceId(spaceId.toString())
  //                  .build());
  //
  //      final var createUpdateCmd =
  //          UpdateCreationCommand.newBuilder()
  //              .updateType(UpdateType.STUDENT_JOINED_SPACE)
  //              .payload(payload)
  //              .targetUserId(organizerUserId)
  //              .createdAt(spaceMemberCreated.timestamp())
  //              .build();
  //      inboxService.addUpdate(createUpdateCmd);
  //    }
  //  }
}
