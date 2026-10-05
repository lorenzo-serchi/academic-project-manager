/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services.internal.request;

import static java.util.stream.Collectors.toMap;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.MapPersistenceExceptions;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.out.RequestCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.projectmanager.core.application.mappers.request.RequestMapper;
import org.codeberg.lorenzosm.projectmanager.core.application.query.RequestQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.request.RequestEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.services.RequestService;
import org.codeberg.lorenzosm.projectmanager.core.application.services.internal.request.strategy.RequestHandler;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest.AssignmentProgressReviewRequestLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request.RequestLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TaskAssignmentRequest.TaskAssignmentRequestLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamJoinRequest.TeamJoinRequestLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamVerificationRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamVerificationRequest.TeamVerificationRequestLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.events.RequestEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.request.RequestDomainService;

@Dependent
public class DefaultRequestService extends AbstractApplicationService<Request>
    implements RequestService {

  private final SpaceMemberRepository spaceMemberRepository;
  private final RequestRepository requestRepository;
  private final RequestQueryRepository requestQueryRepository;
  private final RequestHandler requestHandler;
  private final RequestMapper requestMapper;
  private final RequestDomainService requestDomainService;
  private final RequestEventPublisher eventPublisher;

  @Inject
  DefaultRequestService(
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull RequestRepository requestRepository,
      @Nonnull RequestQueryRepository requestQueryRepository,
      @Nonnull RequestHandler requestHandler,
      @Nonnull RequestMapper requestMapper,
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull RequestEventPublisher eventPublisher) {
    super(requestRepository);
    this.spaceMemberRepository = spaceMemberRepository;
    this.requestRepository = requestRepository;
    this.requestQueryRepository = requestQueryRepository;
    this.requestHandler = requestHandler;
    this.requestMapper = requestMapper;
    this.requestDomainService = requestDomainService;
    this.eventPublisher = eventPublisher;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull RequestDto createRequest(
      @Nonnull RequestCreationCmd creationCmd, @Nonnull RequestFetchOptions fetchOptions) {
    final Request request = requestHandler.createRequest(creationCmd);
    eventPublisher.publish(request.extractDomainEvents());
    return constructDto(request, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull RequestDto reviewRequest(
      @Nonnull RequestReviewCmd requestReviewCmd, @Nonnull RequestFetchOptions fetchOptions) {
    // FIXME [performance] load the necessary fields based on the type of request (o/w lazy
    //  loading happens)
    final Request request = loadRequest(requestReviewCmd.requestId(), fetchOptions);
    final SpaceMember reviewer =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(requestReviewCmd.reviewerUserId())
                    .and(spaceOfTheSpaceMemberIs(request.getSpace())),
                Loading.with(SpaceMemberLoadableField.USER).build())
            .orElseThrow(
                () -> SpaceMemberException.ofNotFoundForUser(requestReviewCmd.reviewerUserId()));
    requestHandler.reviewRequest(request, reviewer, requestReviewCmd);
    eventPublisher.publish(request.extractDomainEvents());
    return constructDto(request, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<RequestDto> listRequests(@Nonnull RequestListQuery query) {
    final CursoredPage<RequestEntityDto> entityDtos = requestQueryRepository.findAll(query);
    return requestMapper.toAppPageDto(entityDtos);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull RequestDto getRequest(@Nonnull RequestFetchQuery query) {
    final Request request = loadRequest(query.requestId(), query.fetchOptions());
    return constructDto(request, query.fetchOptions());
  }

  /**
   * Loads the request alongside the fields expected by {@link #constructDto(Request,
   * RequestFetchOptions)} based on {@code fetchOptions}.
   */
  private @Nonnull Request loadRequest(
      @Nonnull RequestIdExt requestId, @Nonnull RequestFetchOptions fetchOptions) {
    return loadRequest(requestId, fetchOptions, EntityLoadStrategy.ofDefault());
  }

  /**
   * Loads the request alongside the fields expected by {@link #constructDto(Request,
   * RequestFetchOptions)} based on {@code fetchOptions}.
   */
  private @Nonnull Request loadRequest(
      @Nonnull RequestIdExt requestId,
      @Nonnull RequestFetchOptions fetchOptions,
      @Nonnull EntityLoadStrategy<RequestLoadableField> loadStrategy) {
    final var compositeLoadStrategy =
        EntityLoadStrategy.copyOf(loadStrategy)
            .andWith(RequestLoadableField.REQUESTER_USER)
            .andWith(RequestLoadableField.REVIEWER_USER)
            .andWith(RequestLoadableField.SPACE);
    Map<RequestType, Set<? extends EntityLoadableField>> additionalFieldsToLoad =
        Arrays.stream(RequestType.values())
            .collect(
                toMap(
                    f -> f,
                    f ->
                        switch (f) {
                          case ASSIGNMENT_PROGRESS_REVIEW ->
                              Set.of(
                                  AssignmentProgressReviewRequestLoadableField.ASSIGNMENT_TASK,
                                  AssignmentProgressReviewRequestLoadableField.PROGRESS_REVIEW);
                          case TEAM_JOIN -> Set.of(TeamJoinRequestLoadableField.TEAM);
                          case TASK_ASSIGNMENT ->
                              Set.of(
                                  TaskAssignmentRequestLoadableField.TEAM,
                                  TaskAssignmentRequestLoadableField.TASK,
                                  TaskAssignmentRequestLoadableField.ASSIGNMENT);
                          case TEAM_VERIFICATION ->
                              Set.of(TeamVerificationRequestLoadableField.TEAM);
                        }));
    return requestRepository
        .loadById(requestId, compositeLoadStrategy.build(), additionalFieldsToLoad)
        .orElseThrow(() -> RequestException.ofNotFound(requestId));
  }

  /**
   * Constructs a {@code RequestDto} from the provided {@code request} and {@code fetchOptions}.
   *
   * <p><strong>Performance notes</strong>: the {@code request} is expected to be loaded with its
   *
   * <ul>
   *   <li>{@code requester} (and its {@code user}).
   *   <li>{@code reviewer} (and its {@code user}).
   *   <li>{@code space}.
   * </ul>
   *
   * in addition, its:
   *
   * <ul>
   *   <li>{@code assignment} (and its {@code task}) and its {@code progressReview} if it is a
   *       {@link AssignmentProgressReviewRequest}.
   *   <li>{@code team} if it is a {@link TeamJoinRequest}.
   *   <li>{@code team}, its {@code task}, and its {@code assignment} if it is a {@link
   *       TaskAssignmentRequest}.
   *   <li>{@code team} if it is a {@link TeamVerificationRequest}.
   * </ul>
   *
   * @see #loadRequest(RequestIdExt, RequestFetchOptions)
   */
  private <B extends RequestDto.Builder<B>> @Nonnull RequestDto constructDto(
      @Nonnull Request request, @Nonnull RequestFetchOptions fetchOptions) {
    // optionally compute domain capabilities
    final RequestCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(RequestFetchOptionalField.CAPABILITIES)
            ? getDomainCapabilities(request, fetchOptions.requesterUserId())
            : null;
    return requestMapper.toAppDto(request, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  /**
   * <strong>Performance note</strong>: {@code request} is expected to be loaded with its {@code
   * space}.
   */
  private @Nonnull RequestCapabilities<DomainCapability> getDomainCapabilities(
      @Nonnull Request request, @Nullable UserIdExt userId) {

    // load the space member
    final SpaceMember userAsSpaceMember =
        userId != null
            ? spaceMemberRepository
                .loadBy(
                    spaceMemberUserIdIs(userId).and(spaceOfTheSpaceMemberIs(request.getSpace())),
                    Loading.with(SpaceMemberLoadableField.SPACE).build())
                .orElse(null)
            : null;

    return new RequestCapabilities<>(
        requestDomainService.canAcceptRequest(request, userAsSpaceMember),
        requestDomainService.canDenyRequest(request, userAsSpaceMember));
  }
}
