/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.assignment.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.Update;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AddAdvisorToAssignmentCommand;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentCursor;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.GetAssignmentQuery;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.UpdateAssignmentCommand;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentDto;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.core.application.mappers.AssignmentMapper;
import org.codeberg.lorenzosm.core.application.mappers.SpaceMemberMapper;
import org.codeberg.lorenzosm.core.application.services.assignment.AssignmentService;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;

@Dependent
public class DefaultAssignmentService extends AbstractApplicationService<Assignment>
    implements AssignmentService {

  private final SpaceMemberRepository spaceMemberRepository;
  private final SpaceMemberMapper spaceMemberMapper;
  private final UserRepository userRepository;
  private final AssignmentRepository assignmentRepository;
  private final AssignmentQueryRepository assignmentQueryRepository;
  private final AssignmentEventPublisher eventPublisher;
  private final AssignmentMapper assignmentMapper;

  @Inject
  public DefaultAssignmentService(
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull UserRepository userRepository,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull AssignmentQueryRepository assignmentQueryRepository,
      @Nonnull SpaceMemberMapper spaceMemberMapper,
      @Nonnull AssignmentEventPublisher eventPublisher,
      @Nonnull AssignmentMapper assignmentMapper) {
    super(assignmentQueryRepository);
    this.spaceMemberRepository = spaceMemberRepository;
    this.userRepository = userRepository;
    this.assignmentRepository = assignmentRepository;
    this.spaceMemberMapper = spaceMemberMapper;
    this.assignmentQueryRepository = assignmentQueryRepository;
    this.assignmentMapper = assignmentMapper;
    this.eventPublisher = eventPublisher;
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull AssignmentDto getAssignment(@Nonnull GetAssignmentQuery query) {
    final Assignment assignment =
        assignmentRepository
            .findById(query.assignmentId(), LoadStrategy.LOAD_WITH_TEAM_AND_TASK_AND_ADVISORS)
            .orElseThrow(() -> new AssignmentNotFoundException(query.assignmentId()));
    return toDto(assignment);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<AssignmentSummaryDto> listAssignments(
      @Nonnull Query<Assignment, AssignmentCursor> query) {
    final CursoredPage<AssignmentEntityDto> assignments =
        assignmentQueryRepository.listAssignments(query);
    return assignmentMapper.toListableAppDtos(assignments);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull Set<SpaceMemberDto> addAdvisorToAssignment(
      @Nonnull AddAdvisorToAssignmentCommand command) {
    final Assignment assignment =
        assignmentRepository
            .findById(command.assignmentId(), LoadStrategy.LOAD_WITH_ADVISORS_AND_USERS)
            .orElseThrow(() -> new AssignmentNotFoundException(command.assignmentId()));
    final SpaceMember advisor =
        spaceMemberRepository
            .findByUserIdInSpace(
                command.advisorUserId(), assignment.getSpaceId(), NoLoadStrategy.instance())
            // TODO: give feedback on which advisor was not found
            .orElseThrow(SpaceMemberNotFoundException::new);
    assignment.addAdvisor(advisor);

    eventPublisher.publish(assignment.extractDomainEvents());

    final Set<SpaceMember> assignmentAdvisors = assignment.getAdvisors();
    final Set<SpaceMemberDto> advisorsDtos = new HashSet<>();
    for (SpaceMember assignmentAdvisor : assignmentAdvisors) {
      final SpaceMemberDto advisorDto =
          spaceMemberMapper.toAppDto(
              assignmentAdvisor, assignmentAdvisor.getUser(), assignment.getSpaceId());
      advisorsDtos.add(advisorDto);
    }
    return advisorsDtos;
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull AssignmentDto updateAssignment(@Nonnull UpdateAssignmentCommand updateCommand) {
    final Assignment assignment =
        assignmentRepository
            .findById(
                updateCommand.assignmentId(), LoadStrategy.LOAD_WITH_TEAM_AND_TASK_AND_ADVISORS)
            .orElseThrow(() -> new AssignmentNotFoundException(updateCommand.assignmentId()));

    final Update<AssignmentProgress> progressUpdate = updateCommand.progress();
    if (progressUpdate != null) {
      assignment.updateProgress(progressUpdate.getNonNull());
    }

    final Update<AssignmentScore> scoreUpdate = updateCommand.score();
    if (scoreUpdate != null) {
      assignment.grade(scoreUpdate.getNonNull());
    }

    final Update<Boolean> publishedUpdate = updateCommand.published();
    if (publishedUpdate != null) {
      if (publishedUpdate.getNonNull()) {
        assignment.publish();
      } else {
        assignment.unPublish();
      }
    }

    return toDto(assignment);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public void setPendingReview(@Nonnull AssignmentId assignmentId, @Nonnull RequestId requestId) {
    final Assignment assignment =
        assignmentRepository
            .findById(assignmentId, NoLoadStrategy.instance())
            .orElseThrow(() -> new AssignmentNotFoundException(assignmentId));
    assignment.setPendingReviewRequest(requestId);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public void removePendingReview(@Nonnull AssignmentId assignmentId) {
    final Assignment assignment =
        assignmentRepository
            .findById(assignmentId, NoLoadStrategy.instance())
            .orElseThrow(() -> new AssignmentNotFoundException(assignmentId));
    assignment.removePendingReviewRequest();
  }

  /**
   * <Strong>Performance note</Strong>: the assignment is assumed to have been loaded alongside its
   * team (with its members), task, and advisors.
   */
  private @Nonnull AssignmentDto toDto(@Nonnull Assignment assignment) {
    final Set<SpaceMember> advisors = assignment.getAdvisors();
    final Set<UserId> advisorUserIds =
        advisors.stream().map(SpaceMember::getUserId).collect(Collectors.toSet());
    final Team team = assignment.getTeam();
    final Set<UserId> teamMemberUserIds =
        team.getMembers().stream().map(TeamMember::getUserId).collect(Collectors.toSet());

    // load the team member and advisor users with another query
    final Set<User> users =
        userRepository.findByIds(
            Stream.concat(advisorUserIds.stream(), teamMemberUserIds.stream())
                .collect(Collectors.toSet()),
            NoLoadStrategy.instance());

    return assignmentMapper.toAppDto(
        assignment,
        assignment.getTask(),
        assignment.getTeam(),
        assignment.getAdvisors(),
        users.stream()
            .filter(u -> advisorUserIds.contains(u.getUserId()))
            .collect(Collectors.toSet()),
        assignment.getTeam().getMembers(),
        users.stream()
            .filter(u -> teamMemberUserIds.contains(u.getUserId()))
            .collect(Collectors.toSet()));
  }
}
