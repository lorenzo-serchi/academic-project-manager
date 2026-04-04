/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.assignment;

import static org.codeberg.lorenzosm.common.adapters.messaging.Aggregates.ASSIGNMENT;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Produces;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventHandlers;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentCreatedDto;
import org.codeberg.lorenzosm.core.application.dto.inbox.in.CreateUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.update.out.payloads.AssignmentCreatedPayloadDto;
import org.codeberg.lorenzosm.core.application.mappers.UpdatePayloadMapper;
import org.codeberg.lorenzosm.core.application.services.inbox.InboxService;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.Team.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;

public class AssignmentEventSubscriber {

  private final IdMapper idMapper;
  private final TeamRepository teamRepository;
  private final InboxService inboxService;
  private final UpdatePayloadMapper updatePayloadMapper;

  @Inject
  AssignmentEventSubscriber(
      @Nonnull IdMapper idMapper,
      @Nonnull TeamRepository teamRepository,
      @Nonnull InboxService inboxService,
      @Nonnull UpdatePayloadMapper updatePayloadMapper) {
    this.idMapper = idMapper;
    this.teamRepository = teamRepository;
    this.inboxService = inboxService;
    this.updatePayloadMapper = updatePayloadMapper;
  }

  @Produces
  @ApplicationScoped
  DomainEventHandlers eventHandlers() {
    return DomainEventHandlers.newBuilder()
        .forAggregateType(ASSIGNMENT)
        .withSubscriberId("AssignmentDomainEventSubscriber")
        .onEvent(AssignmentCreatedDto.class, this::dispatchToInbox)
        .build();
  }

  void dispatchToInbox(@Nonnull AssignmentCreatedDto assignmentCreated) {
    // fetch team and space info
    final TeamId teamId =
        idMapper.toDomainThrowingOnInvalid(
            assignmentCreated.payload().teamId(), TeamId::of, TeamNotFoundException::new);
    final Team team =
        teamRepository
            .findById(teamId, LoadStrategy.LOAD_WITH_SPACE_AND_MEMBERS)
            .orElseThrow(() -> new TeamNotFoundException(teamId));
    final Space space = team.getSpace();

    // collect user identifiers to dispatch update to
    final Set<UserId> teamMembersUserIds =
        team.getMembers().stream().map(TeamMember::getUserId).collect(Collectors.toSet());
    final Set<UserId> advisorsUserIds =
        idMapper.toDomainThrowingOnInvalid(
            assignmentCreated.payload().advisorUserIds(), UserId::of, UserNotFoundException::new);
    final Set<UserId> targetUserIds =
        Stream.of(teamMembersUserIds, advisorsUserIds)
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    final String payload =
        updatePayloadMapper.toDomain(
            AssignmentCreatedPayloadDto.newBuilder()
                .taskTitle(assignmentCreated.payload().taskTitle())
                .assignmentId(assignmentCreated.aggregateId())
                .spaceId(space.getSpaceId().asString())
                .spaceName(space.getName().getText())
                .build());

    final CreateUpdateCommand createUpdateCmd =
        CreateUpdateCommand.newBuilder()
            .updateType(UpdateType.ASSIGNMENT_CREATED)
            .payload(payload)
            .targetUserIds(targetUserIds)
            .createdAt(assignmentCreated.timestamp())
            .build();

    inboxService.addUpdate(createUpdateCmd);
  }
}
