/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.announcement;

import jakarta.enterprise.context.Dependent;

@Dependent
public class AnnouncementEventSubscriber {

  // TODO [messaging] align this old commented code

  //  private final UpdatePayloadMapper updatePayloadMapper;
  //  private final InboxService inboxService;
  //  private final SpaceMemberQueryRepository spaceMemberQueryRepository;
  //  private final IdMapper idMapper;
  //
  //  @Inject
  //  public AnnouncementEventSubscriber(
  //      @Nonnull UpdatePayloadMapper updatePayloadMapper,
  //      @Nonnull InboxService inboxService,
  //      @Nonnull SpaceMemberQueryRepository spaceMemberQueryRepository,
  //      @Nonnull IdMapper idMapper) {
  //    this.updatePayloadMapper = updatePayloadMapper;
  //    this.inboxService = inboxService;
  //    this.spaceMemberQueryRepository = spaceMemberQueryRepository;
  //    this.idMapper = idMapper;
  //  }
  //
  //  @Produces
  //  @ApplicationScoped
  //  DomainEventHandlers eventHandlers() {
  //    return DomainEventHandlers.newBuilder()
  //        .forAggregateType(AggregateType.ANNOUNCEMENT)
  //        .onEvent(AnnouncementCreatedDto.class, this::dispatchToInbox)
  //        .build();
  //  }
  //
  //  void dispatchToInbox(@Nonnull AnnouncementCreatedDto announcementCreated) {
  //    throw new UnsupportedOperationException();
  //    //    final SpaceId spaceId =
  //    //        idMapper.toDomainThrowingOnInvalid(
  //    //            announcementCreated.payload().spaceId(), SpaceId::of,
  //    //   SpaceNotFoundException::new);
  //    //
  //    //    final int pageSize = 100;
  //    //    final long pagesLimit =
  //    //        Math.ceilDiv(SpaceMemberDomainService.SPACE_MEMBERS_LIMIT, pageSize);
  //    //    int currentPage = 0;
  //    //    while (currentPage < pagesLimit) {
  //    //      final Set<UserId> targetUserIds =
  //    //          new HashSet<>(spaceMemberQueryRepository.findAllUserIds(spaceId, currentPage,
  //    //   pageSize));
  //    //      if (targetUserIds.isEmpty()) {
  //    //        break;
  //    //      }
  //    //      final String payload =
  //    //          updatePayloadMapper.toDomain(
  //    //              AnnouncementCreatedUpdatePayloadDto.newBuilder()
  //    //                  .announcementTitle(announcementCreated.payload().title())
  //    //                  .spaceName(announcementCreated.payload().spaceName())
  //    //                  .spaceId(announcementCreated.payload().spaceId())
  //    //                  .build());
  //    //      final var createUpdateCmd =
  //    //          UpdateCreationCommand.newBuilder()
  //    //              .updateType(UpdateType.ANNOUNCEMENT_CREATED)
  //    //              .payload(payload)
  //    //              .targetUserIds(targetUserIds)
  //    //              .createdAt(announcementCreated.timestamp())
  //    //              .build();
  //    //      inboxService.addUpdate(createUpdateCmd);
  //    //      currentPage++;
  //    //    }
  //  }
}
