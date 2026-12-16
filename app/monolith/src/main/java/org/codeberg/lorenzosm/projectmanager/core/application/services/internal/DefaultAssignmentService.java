/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services.internal;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.allHold;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelSpecification.labelIsAssignedToTaskOfAssignment;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberIsAdvisorToAssignment;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberRoleIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationException;
import org.codeberg.lorenzosm.projectmanager.common.application.LockType;
import org.codeberg.lorenzosm.projectmanager.common.application.MapPersistenceExceptions;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.application.util.NonNullableUpdate;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Locking;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.command.AdvisorAssignmentCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.command.AssignmentUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query.AssignmentListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.out.AssignmentCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.out.AssignmentDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.mappers.AssignmentMapper;
import org.codeberg.lorenzosm.projectmanager.core.application.query.AssignmentQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.LabelQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.SpaceMemberQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.AssignmentEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.LabelEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.services.AssignmentService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment.AssignmentLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentStatus;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.AssignmentDomainService;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.AssignmentProgressReviewDomainService;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.TopicDomainService;

@Dependent
public class DefaultAssignmentService extends AbstractApplicationService<Assignment>
    implements AssignmentService {

  private final Clock clock;
  private final SpaceMemberRepository spaceMemberRepository;
  private final SpaceMemberQueryRepository spaceMemberQueryRepository;
  private final AssignmentRepository assignmentRepository;
  private final LabelQueryRepository labelQueryRepository;
  private final AssignmentQueryRepository assignmentQueryRepository;
  private final AssignmentDomainService assignmentDomainService;
  private final AssignmentProgressReviewDomainService assignmentProgressReviewDomainService;
  private final AssignmentEventPublisher eventPublisher;
  private final AssignmentMapper assignmentMapper;
  private final UserRepository userRepository;
  private final TopicDomainService topicDomainService;

  @Inject
  public DefaultAssignmentService(
      @Nonnull Clock clock,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull SpaceMemberQueryRepository spaceMemberQueryRepository,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull AssignmentQueryRepository assignmentQueryRepository,
      @Nonnull LabelQueryRepository labelQueryRepository,
      @Nonnull AssignmentDomainService assignmentDomainService,
      @Nonnull AssignmentProgressReviewDomainService assignmentProgressReviewDomainService,
      @Nonnull AssignmentEventPublisher eventPublisher,
      @Nonnull AssignmentMapper assignmentMapper,
      @Nonnull UserRepository userRepository,
      @Nonnull TopicDomainService topicDomainService) {
    super(assignmentRepository);
    this.clock = clock;
    this.spaceMemberRepository = spaceMemberRepository;
    this.spaceMemberQueryRepository = spaceMemberQueryRepository;
    this.assignmentRepository = assignmentRepository;
    this.assignmentQueryRepository = assignmentQueryRepository;
    this.labelQueryRepository = labelQueryRepository;
    this.assignmentDomainService = assignmentDomainService;
    this.assignmentProgressReviewDomainService = assignmentProgressReviewDomainService;
    this.assignmentMapper = assignmentMapper;
    this.eventPublisher = eventPublisher;
    this.userRepository = userRepository;
    this.topicDomainService = topicDomainService;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull AssignmentDto updateAssignment(
      @Nonnull AssignmentUpdateCommand updateCmd, @Nonnull AssignmentFetchOptions fetchOptions) {
    final Assignment assignment = loadAssignment(updateCmd.assignmentId(), fetchOptions);
    final Instant now = clock.instant();

    final NonNullableUpdate<AssignmentProgress> progressUpdate = updateCmd.progress();
    if (progressUpdate != null) {
      assignmentDomainService.changeAssignmentProgress(assignment, progressUpdate.get(), now);
    }
    final NonNullableUpdate<AssignmentScore> scoreUpdate = updateCmd.score();
    if (scoreUpdate != null) {
      assignmentDomainService.changeAssignmentScore(assignment, scoreUpdate.get(), now);
    }
    final NonNullableUpdate<AssignmentStatus> statusUpdate = updateCmd.status();
    if (statusUpdate != null) {
      assignmentDomainService.changeAssignmentStatus(assignment, statusUpdate.get(), now);
    }

    eventPublisher.publish(assignment.extractDomainEvents());

    return constructDto(assignment, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void addAdvisorToAssignment(@Nonnull AdvisorAssignmentCommand advisorAssignmentCmd) {
    final Assignment assignment =
        assignmentRepository
            .loadById(
                advisorAssignmentCmd.assignmentId(),
                Loading.with(AssignmentLoadableField.ADVISORS)
                    .andWith(AssignmentLoadableField.ADVISOR_USER)
                    .andWith(AssignmentLoadableField.SPACE)
                    .build())
            .orElseThrow(() -> AssignmentException.ofNotFound(advisorAssignmentCmd.assignmentId()));
    final SpaceMember advisor =
        spaceMemberRepository
            .loadBy(
                allHold(
                    List.of(
                        spaceOfTheSpaceMemberIs(assignment.getSpace()),
                        spaceMemberIdIs(advisorAssignmentCmd.advisorId()),
                        spaceMemberRoleIs(SpaceRole.ADVISOR))),
                Locking.with(LockType.OPTIMISTIC))
            .orElseThrow(() -> SpaceMemberException.ofNotFound(advisorAssignmentCmd.advisorId()));

    assignmentDomainService.addAdvisorToAssignment(assignment, advisor, clock.instant());

    eventPublisher.publish(assignment.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void removeAdvisorFromAssignment(@Nonnull AdvisorAssignmentCommand advisorRemovalCmd) {
    final Assignment assignment =
        assignmentRepository
            .loadById(advisorRemovalCmd.assignmentId())
            .orElseThrow(() -> AssignmentException.ofNotFound(advisorRemovalCmd.assignmentId()));
    final SpaceMember advisor =
        spaceMemberRepository
            .loadBy(
                spaceMemberIsAdvisorToAssignment(assignment)
                    .and(spaceMemberIdIs(advisorRemovalCmd.advisorId())),
                Locking.with(LockType.OPTIMISTIC))
            .orElseThrow(() -> SpaceMemberException.ofNotFound(advisorRemovalCmd.advisorId()));

    assignmentDomainService.removeAdvisorFromAssignment(assignment, advisor, clock.instant());

    eventPublisher.publish(assignment.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void setPendingReview(
      @Nonnull AssignmentIdExt assignmentId, @Nonnull RequestIdExt requestId) {
    final Assignment assignment =
        assignmentRepository
            .loadById(assignmentId, Locking.with(LockType.OPTIMISTIC))
            .orElseThrow(() -> AssignmentException.ofNotFound(assignmentId));
    assignment.setPendingReviewRequest(requestId);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void removePendingReview(@Nonnull AssignmentIdExt assignmentId) {
    final Assignment assignment =
        assignmentRepository
            .loadById(assignmentId, Locking.with(LockType.OPTIMISTIC))
            .orElseThrow(() -> AssignmentException.ofNotFound(assignmentId));
    assignment.removePendingReviewRequest();
  }

  @Override
  public void tombstoneAssignment(@Nonnull AssignmentIdExt assignmentId) {
    final Assignment assignment =
        assignmentRepository
            .loadById(
                assignmentId,
                Loading.with(AssignmentLoadableField.TASK_CREATOR)
                    .andWith(AssignmentLoadableField.TEAM)
                    .andWith(AssignmentLoadableField.SPACE)
                    .lockingWith(LockType.OPTIMISTIC)
                    .build())
            .orElseThrow(() -> AssignmentException.ofNotFound(assignmentId));
    final Set<SpaceMember> advisors =
        spaceMemberRepository.loadAll(
            spaceMemberIsAdvisorToAssignment(assignment), Locking.with(LockType.OPTIMISTIC));
    assignmentDomainService.tombstoneAssignment(assignment, advisors, clock.instant());
    eventPublisher.publish(assignment.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull AssignmentDto getAssignment(@Nonnull AssignmentFetchQuery query) {
    final Assignment assignment = loadAssignment(query.assignmentId(), query.fetchOptions());
    return constructDto(assignment, query.fetchOptions());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<AssignmentDto> listAssignments(
      @Nonnull AssignmentListQuery query) {
    final CursoredPage<AssignmentEntityDto> assignments = assignmentQueryRepository.findAll(query);
    return assignmentMapper.toAppPageDto(assignments, query.fieldsToInclude());
  }

  /**
   * Loads the assignment alongside its team and task depending on {@code fetchOptions}.
   *
   * @see #constructDto(Assignment, AssignmentFetchOptions)
   */
  private @Nonnull Assignment loadAssignment(
      @Nonnull AssignmentIdExt assignmentId, @Nonnull AssignmentFetchOptions fetchOptions) {
    final Set<AssignmentLoadableField> fieldsToLoad = new HashSet<>();
    if (fetchOptions.fieldsToInclude().contains(AssignmentFetchOptionalField.TEAM)) {
      fieldsToLoad.add(AssignmentLoadableField.TEAM);
    }
    if (fetchOptions.fieldsToInclude().contains(AssignmentFetchOptionalField.TASK)) {
      fieldsToLoad.add(AssignmentLoadableField.TASK);
    }
    return assignmentRepository
        .loadById(assignmentId, Loading.with(fieldsToLoad).build())
        .orElseThrow(() -> AssignmentException.ofNotFound(assignmentId));
  }

  /**
   * Constructs a {@code AssignmentDto} from the provided {@code assignment} and {@code
   * fetchOptions}
   *
   * <p><strong>Performance notes</strong>:
   *
   * <p>0-6 queries are performed depending on {@code fetchOptions}.
   *
   * <p>The assignment is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code team} if {@link AssignmentFetchOptionalField#TEAM TEAM} is required in {@code
   *       fetchOptions}.
   *   <li>{@code task} if {@link AssignmentFetchOptionalField#TASK TASK} is required in {@code
   *       fetchOptions}.
   * </ul>
   */
  private @Nonnull AssignmentDto constructDto(
      @Nonnull Assignment assignment, @Nonnull AssignmentFetchOptions fetchOptions) {
    // optionally load the team leader's user information
    final User teamLeaderUser =
        fetchOptions.fieldsToInclude().contains(AssignmentFetchOptionalField.TEAM)
            ? userRepository
                .loadById(assignment.getTeam().getLeaderUserId())
                .orElseThrow(
                    () ->
                        ApplicationException.ofDataCorruption(
                            "Could not find user for leader of team with team id: '"
                                + assignment.getTeam().getTeamId()
                                + "'"))
            : null;

    // optionally find the assigned advisors (with their user information)
    final CursoredPage<SpaceMemberEntityDto> assignedAdvisors =
        fetchOptions.fieldsToInclude().contains(AssignmentFetchOptionalField.ADVISORS)
            ? spaceMemberQueryRepository.findAll(
                SpaceMemberListQuery.newBuilder(clock.instant())
                    .filterBy(spaceMemberIsAdvisorToAssignment(assignment))
                    .sortBy(fetchOptions.advisorsSortRules())
                    .limit(fetchOptions.advisorsLimit())
                    .fieldsToInclude(Set.of(SpaceMemberListOptionalField.USER))
                    .build())
            : null;

    // optionally find the labels of the assignment's task
    final CursoredPage<LabelEntityDto> assignmentLabels =
        fetchOptions.fieldsToInclude().contains(AssignmentFetchOptionalField.LABELS)
            ? labelQueryRepository.findAll(
                LabelListQuery.newBuilder(clock.instant())
                    .filterBy(labelIsAssignedToTaskOfAssignment(assignment))
                    .sortBy(fetchOptions.advisorsSortRules())
                    .limit(fetchOptions.labelsLimit())
                    .build())
            : null;

    // optionally compute the domain capabilities
    final AssignmentCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(AssignmentFetchOptionalField.CAPABILITIES)
            ? getDomainCapabilities(assignment, fetchOptions.requesterUserId())
            : null;

    return assignmentMapper.toAppDto(
        assignment,
        teamLeaderUser,
        assignedAdvisors,
        assignmentLabels,
        domainCapabilities,
        fetchOptions.fieldsToInclude());
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code assignment} is expected to be loaded with its {@code space}.
   *   <li>0-3 queries are performed.
   * </ul>
   */
  private @Nonnull AssignmentCapabilities<DomainCapability> getDomainCapabilities(
      @Nonnull Assignment assignment, @Nullable UserIdExt userId) {

    // load the user as a space member
    final SpaceMember userAsSpaceMember =
        userId != null
            ? spaceMemberRepository
                .loadBy(
                    spaceMemberUserIdIs(userId).and(spaceOfTheSpaceMemberIs(assignment.getSpace())),
                    Loading.with(SpaceMemberLoadableField.USER).build())
                .orElse(null)
            : null;

    return new AssignmentCapabilities<>(
        assignmentProgressReviewDomainService.canCreateProgressReview(assignment),
        topicDomainService.canCreateTopic(assignment, userAsSpaceMember),
        assignmentDomainService.canChangeAssignmentProgress(assignment),
        assignmentDomainService.canChangeAssignmentScore(assignment),
        assignmentDomainService.canPublishAssignment(assignment),
        assignmentDomainService.canUnpublishAssignment(assignment),
        assignmentDomainService.canAddAdvisors(assignment),
        assignmentDomainService.canRemoveAdvisors(assignment),
        assignmentDomainService.canTombstoneAssignment(assignment));
  }
}
