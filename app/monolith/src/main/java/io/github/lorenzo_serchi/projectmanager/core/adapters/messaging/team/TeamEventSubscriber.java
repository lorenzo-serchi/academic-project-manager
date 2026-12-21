/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.team;

public class TeamEventSubscriber {

  // TODO [messaging] align this old commented code

  //  private final UserIdUtils userIdUtils;
  //  private final InboxService inboxService;
  //  private final UpdatePayloadMapper updatePayloadMapper;
  //  private final TeamRepository teamRepository;
  //  private final TeamEventMapper teamEventMapper;
  //  private final RequestRepository requestRepository;
  //
  //  TeamEventSubscriber(
  //      @Nonnull UserIdUtils userIdUtils,
  //      @Nonnull InboxService inboxService,
  //      @Nonnull UpdatePayloadMapper updatePayloadMapper,
  //      @Nonnull TeamRepository teamRepository,
  //      @Nonnull TeamEventMapper teamEventMapper,
  //      @Nonnull RequestRepository requestRepository) {
  //    this.userIdUtils = userIdUtils;
  //    this.inboxService = inboxService;
  //    this.updatePayloadMapper = updatePayloadMapper;
  //    this.teamRepository = teamRepository;
  //    this.teamEventMapper = teamEventMapper;
  //    this.requestRepository = requestRepository;
  //  }
  //
  //  @Produces
  //  @ApplicationScoped
  //  DomainEventHandlers eventHandlers() {
  //    return DomainEventHandlers.newBuilder()
  //        .forAggregateType(Aggregates.TEAM)
  //        .withSubscriberId("TeamDomainEventSubscriber")
  //        .onEvent(TeamVerifiedDto.class, this::dispatchToInbox)
  //        .onEvent(TeamVerifiedDto.class, this::cancelPendingRequest)
  //        .build();
  //  }
  //
  //  void cancelPendingRequest(@Nonnull TeamVerifiedDto eventDto) {
  //    final TeamVerified teamVerified = teamEventMapper.toDomain(eventDto);
  //    requestRepository
  //        .loadPendingTeamVerificationRequest(teamVerified.aggregateId(), Tombstoned.EXCLUDE)
  //        .ifPresent(Request::cancel);
  //  }
  //
  //  void dispatchToInbox(@Nonnull TeamVerifiedDto eventDto) {
  //    final TeamVerified teamVerified = teamEventMapper.toDomain(eventDto);
  //
  //    final TeamId teamId = teamVerified.aggregateId();
  //    final Team team =
  //        teamRepository
  //            .loadById(teamId, LoadStrategy.LOAD_WITH_SPACE, Tombstoned.EXCLUDE, LockType.NONE)
  //            .orElseThrow(() -> TeamException.ofNotFound(teamId));
  //
  //    final String payload =
  //        updatePayloadMapper.toDomain(
  //            TeamPayloadDto.newBuilder()
  //                .teamId(teamVerified.aggregateId().toString())
  //                .spaceId(team.getSpace().getSpaceId().toString())
  //                .spaceName(team.getSpace().getName().getText())
  //                .build());
  //
  //    final var createUpdateCmd =
  //        UpdateCreationCommand.newBuilder()
  //            .updateType(UpdateType.TEAM_VERIFIED)
  //            .payload(payload)
  //            .targetUserIds(userIdUtils.getForTeamMembers(teamId))
  //            .createdAt(teamVerified.timestamp())
  //            .build();
  //    inboxService.addUpdate(createUpdateCmd);
  //  }
}
