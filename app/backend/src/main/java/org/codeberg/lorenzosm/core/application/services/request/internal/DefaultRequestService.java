/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.util.TransactionUtils;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.request.in.GetRequestQuery;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestCursor;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.mappers.request.RequestMapper;
import org.codeberg.lorenzosm.core.application.services.request.RequestService;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.RequestEntityDto;
import org.codeberg.lorenzosm.core.application.services.request.internal.strategy.RequestHandler;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.request.exceptions.RequestException;
import org.codeberg.lorenzosm.core.domain.model.request.exceptions.RequestNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.services.RequestDomainService;

@Dependent
public class DefaultRequestService extends AbstractApplicationService<Request>
    implements RequestService {

  private final SpaceMemberRepository spaceMemberRepository;
  private final RequestRepository requestRepository;
  private final RequestQueryRepository requestQueryRepository;
  private final RequestHandler requestHandler;
  private final RequestMapper requestMapper;
  private final TransactionUtils transactionUtils;
  private final RequestDomainService requestDomainService;
  private final RequestEventPublisher requestEventPublisher;

  @Inject
  DefaultRequestService(
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull RequestRepository requestRepository,
      @Nonnull RequestQueryRepository requestQueryRepository,
      @Nonnull RequestHandler requestHandler,
      @Nonnull RequestMapper requestMapper,
      @Nonnull TransactionUtils transactionUtils,
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull RequestEventPublisher requestEventPublisher) {
    super(requestQueryRepository);
    this.spaceMemberRepository = spaceMemberRepository;
    this.requestRepository = requestRepository;
    this.requestQueryRepository = requestQueryRepository;
    this.requestHandler = requestHandler;
    this.requestMapper = requestMapper;
    this.transactionUtils = transactionUtils;
    this.requestDomainService = requestDomainService;
    this.requestEventPublisher = requestEventPublisher;
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull RequestDto createRequest(@Nonnull CreateRequestCmd createCommand) {
    return requestHandler.createRequest(createCommand);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull RequestDto getRequest(@Nonnull GetRequestQuery query) {
    final Request request =
        requestRepository
            .findById(Request.class, query.requestId(), Request.LoadStrategy.LOAD_PLAN_1)
            .orElseThrow(() -> new RequestNotFoundException(query.requestId()));

    final User reviewerUser =
        request.getReviewer() != null ? request.getReviewer().getUser() : null;

    return requestMapper.toAppDto(
        request, request.getSpace().getSpaceId(), request.getRequester().getUser(), reviewerUser);
  }

  @Transactional(dontRollbackOn = RequestException.class)
  @MapPersistenceExceptions
  @Override
  public @Nonnull RequestDto reviewRequest(@Nonnull ReviewRequestCmd reviewRequestCmd) {
    final Request request =
        requestRepository
            .findById(Request.class, reviewRequestCmd.requestId(), Request.LoadStrategy.LOAD_PLAN_1)
            .orElseThrow(() -> new RequestNotFoundException(reviewRequestCmd.requestId()));

    final SpaceMember reviewer =
        spaceMemberRepository
            .findByUserIdInSpace(
                reviewRequestCmd.reviewerUserId(),
                request.getSpace().getSpaceId(),
                LoadStrategy.LOAD_WITH_USER)
            .orElseThrow(SpaceMemberNotFoundException::new);

    try {
      return transactionUtils.runInNewTransaction(
          () ->
              requestHandler.reviewRequest(
                  request,
                  request.getSpace().getSpaceId(),
                  request.getRequester().getUser(),
                  reviewer,
                  reviewer.getUser(),
                  reviewRequestCmd));
    } catch (DomainException e) {
      if (!(e instanceof RequestException)) {
        transactionUtils.runInNewTransaction(
            () -> {
              requestDomainService.cancelRequest(request);
              requestEventPublisher.publish(request.extractDomainEvents());
            });
        throw RequestException.ofUnreviewableRequestDueToViolatedInvariant();
      }
      throw e;
    }
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<RequestDto> listRequests(
      @Nonnull Query<Request, RequestCursor> query) {
    final CursoredPage<RequestEntityDto> entityDtos = requestQueryRepository.findAll(query);
    return requestMapper.toListableAppDtos(entityDtos);
  }
}
