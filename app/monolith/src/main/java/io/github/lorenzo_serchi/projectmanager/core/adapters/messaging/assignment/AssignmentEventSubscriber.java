/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.assignment;

public class AssignmentEventSubscriber {

  // TODO [messaging] align this old commented code

  //  private final IdMapper idMapper;
  //  private final TeamRepository teamRepository;
  //  private final SpaceMemberRepository spaceMemberRepository;
  //  private final AssignmentRepository assignmentRepository;
  //  private final ResourceRepository resourceRepository;
  //  private final ResourceDomainService resourceDomainService;
  //  private final RequestQueryRepository requestQueryRepository;
  //  private final InboxService inboxService;
  //  private final UpdatePayloadMapper updatePayloadMapper;
  //
  //  @Inject
  //  AssignmentEventSubscriber(
  //      @Nonnull IdMapper idMapper,
  //      @Nonnull TeamRepository teamRepository,
  //      @Nonnull SpaceMemberRepository spaceMemberRepository,
  //      @Nonnull AssignmentRepository assignmentRepository,
  //      @Nonnull ResourceRepository resourceRepository,
  //      @Nonnull ResourceDomainService resourceDomainService,
  //      @Nonnull RequestQueryRepository requestQueryRepository,
  //      @Nonnull InboxService inboxService,
  //      @Nonnull UpdatePayloadMapper updatePayloadMapper) {
  //    this.idMapper = idMapper;
  //    this.teamRepository = teamRepository;
  //    this.spaceMemberRepository = spaceMemberRepository;
  //    this.assignmentRepository = assignmentRepository;
  //    this.resourceRepository = resourceRepository;
  //    this.resourceDomainService = resourceDomainService;
  //    this.requestQueryRepository = requestQueryRepository;
  //    this.inboxService = inboxService;
  //    this.updatePayloadMapper = updatePayloadMapper;
  //  }
  //
  //  @Produces
  //  @ApplicationScoped
  //  DomainEventHandlers eventHandlers() {
  //    return DomainEventHandlers.newBuilder()
  //        .forAggregateType(ASSIGNMENT)
  //        .withSubscriberId("AssignmentDomainEventSubscriber")
  //        .onEvent(AssignmentCreatedDto.class, this::cancelPendingTaskAssignmentRequests)
  //        .onEvent(AssignmentCreatedDto.class, this::dispatchToInbox)
  //        .onEvent(AssignmentCreatedDto.class, this::initializeResourceTree)
  //        .build();
  //  }
  //
  //  void cancelPendingTaskAssignmentRequests(@Nonnull AssignmentCreatedDto assignmentCreated) {
  //    final TaskId taskId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            assignmentCreated.payload().taskId(), TaskId::of, TaskException::ofNotFound);
  //
  // requestQueryRepository.loadAllPendingTaskAssignmentRequests(taskId).forEach(Request::cancel);
  //  }
  //
  //  void dispatchToInbox(@Nonnull AssignmentCreatedDto assignmentCreated) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    // fetch team and space info
  //    final TeamId teamId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            assignmentCreated.payload().teamId(), TeamId::of, TeamException::ofNotFound);
  //    final Team team =
  //        teamRepository
  //            .loadById(
  //                teamId, LoadStrategy.LOAD_WITH_SPACE_AND_MEMBERS, Tombstoned.EXCLUDE,
  // LockType.NONE)
  //            .orElseThrow(() -> TeamException.ofNotFound(teamId));
  //    final Space space = team.getSpace();
  //
  //    // collect user identifiers to dispatch update to
  //    final Set<UserId> teamMembersUserIds =
  //        team.getMembers().stream().map(TeamMember::getUserId).collect(Collectors.toSet());
  //    final Set<UserId> advisorsUserIds =
  //        idMapper.toDomainThrowingOnInvalid(
  //            assignmentCreated.payload().advisorUserIds(), UserId::of,
  // UserException::ofNotFound);
  //    final Set<UserId> targetUserIds =
  //        Stream.of(teamMembersUserIds, advisorsUserIds)
  //            .flatMap(Set::stream)
  //            .collect(Collectors.toSet());
  //
  //    final String payload =
  //        updatePayloadMapper.toDomain(
  //            AssignmentCreatedUpdatePayloadDto.newBuilder()
  //                .taskTitle(assignmentCreated.payload().taskTitle())
  //                .assignmentId(assignmentCreated.aggregateId())
  //                .spaceId(space.getSpaceId().toString())
  //                .spaceName(space.getName().getText())
  //                .build());
  //
  //    final UpdateCreationCommand createUpdateCmd =
  //        UpdateCreationCommand.newBuilder()
  //            .updateType(UpdateType.ASSIGNMENT_CREATED)
  //            .payload(payload)
  //            .targetUserIds(targetUserIds)
  //            .createdAt(assignmentCreated.timestamp())
  //            .build();
  //
  //    inboxService.addUpdate(createUpdateCmd);
  //  }
  //
  //  void initializeResourceTree(@Nonnull AssignmentCreatedDto assignmentCreated) {
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final AssignmentId assignmentId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            assignmentCreated.aggregateId(), AssignmentId::of, AssignmentException::ofNotFound);
  //
  //    final Assignment assignment =
  //        assignmentRepository
  //            .loadById(assignmentId, NoLoadStrategy.instance(), Tombstoned.EXCLUDE,
  // LockType.NONE)
  //            .orElseThrow(() -> AssignmentException.ofNotFound(assignmentId));
  //
  //    // FIXME [maintainability] [dry] convert with event mapper (toDomain())
  //    final TeamId teamId =
  //        idMapper.toDomainThrowingOnInvalid(
  //            assignmentCreated.payload().teamId(), TeamId::of, TeamException::ofNotFound);
  //
  //    final SpaceMember assignmentLeader =
  //        spaceMemberRepository
  //            .loadBy(spaceMemberIsLeaderOfTeam(teamId))
  //            .orElseThrow(SpaceMemberException::ofNotFound);
  //
  //    // TODO [performance] make sure assignment is loaded with space
  //    final Set<Resource> initialResources =
  //        resourceDomainService.initializeResourceTree(assignment, assignmentLeader);
  //    resourceRepository.addAll(initialResources);
  //  }
}
