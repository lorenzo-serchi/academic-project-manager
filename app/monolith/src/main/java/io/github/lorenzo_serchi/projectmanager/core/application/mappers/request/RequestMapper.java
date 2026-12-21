/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review.RequestReviewDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.UserMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.AssignmentProgressReviewRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.RequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.TaskAssignmentRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.TeamJoinRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.TeamVerificationRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamJoinRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest;

@ApplicationScoped
public class RequestMapper {

  private final UserMapper userMapper;
  private final RequestStatusMapper requestStatusMapper;
  private final PageMapper pageMapper;

  @Inject
  public RequestMapper(
      @Nonnull UserMapper userMapper,
      @Nonnull RequestStatusMapper requestStatusMapper,
      @Nonnull PageMapper pageMapper) {
    this.userMapper = userMapper;
    this.requestStatusMapper = requestStatusMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * Map the provided {@code request} to a {@code RequestDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>: the {@code request} is expected to be loaded with its:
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
   * @throws NullPointerException if {@code domainCapabilities} is {@code null} and {@link
   *     RequestFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}.
   */
  public <B extends RequestDto.Builder<B>> @Nonnull RequestDto toAppDto(
      @Nonnull Request request,
      @Nullable RequestCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<RequestFetchOptionalField> fieldsToInclude) {
    final B requestDtoBuilder =
        switch (request.getType()) {
          case ASSIGNMENT_PROGRESS_REVIEW ->
              CDI.current()
                  .select(AssignmentProgressReviewRequestMapper.class)
                  .get()
                  .toAppDtoBuilder((AssignmentProgressReviewRequest) request);
          case TEAM_JOIN ->
              CDI.current()
                  .select(TeamJoinRequestMapper.class)
                  .get()
                  .toAppDtoBuilder((TeamJoinRequest) request);
          case TASK_ASSIGNMENT ->
              CDI.current()
                  .select(TaskAssignmentRequestMapper.class)
                  .get()
                  .toAppDtoBuilder((TaskAssignmentRequest) request);
          case TEAM_VERIFICATION ->
              CDI.current()
                  .select(TeamVerificationRequestMapper.class)
                  .get()
                  .toAppDtoBuilder((TeamVerificationRequest) request);
        };
    return doToAppDto(requestDtoBuilder, request, domainCapabilities, fieldsToInclude);
  }

  public @Nonnull CursoredPageDto<RequestDto> toAppPageDto(
      @Nonnull CursoredPage<RequestEntityDto> entityDtos) {
    return pageMapper.toAppDto(entityDtos, this::doToAppDto);
  }

  <B extends Builder<B>> @Nonnull B mapCommonFieldsOfReview(
      @Nonnull B reviewDtoBuilder, @Nonnull Request request) {
    return reviewDtoBuilder
        .reasonOfDenial(
            request.getReasonOfDenial() != null ? request.getReasonOfDenial().getText() : null)
        .reviewer(
            userMapper.toSummaryAppDto(Objects.requireNonNull(request.getReviewer()).getUser()))
        .reviewedAt(Objects.requireNonNull(request.getReviewedAt()));
  }

  <B extends Builder<B>> @Nonnull B mapCommonFieldsOfReview(
      @Nonnull B reviewDtoBuilder, @Nonnull RequestEntityDto entityDto) {
    return reviewDtoBuilder
        .reasonOfDenial(
            entityDto.reasonOfDenial() != null ? entityDto.reasonOfDenial().getText() : null)
        .reviewer(userMapper.toSummaryAppDto(Objects.requireNonNull(entityDto.reviewer())))
        .reviewedAt(Objects.requireNonNull(entityDto.reviewedAt()));
  }

  private <B extends RequestDto.Builder<B>> @Nonnull RequestDto doToAppDto(
      @Nonnull B requestDtoBuilder,
      @Nonnull Request request,
      @Nullable RequestCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<RequestFetchOptionalField> fieldsToInclude) {
    // non-optional fields
    final var requestDto =
        requestDtoBuilder
            .id(request.getRequestId().toString())
            .spaceId(request.getSpace().getSpaceId().toString())
            .spaceName(request.getSpace().getName().getText())
            .status(requestStatusMapper.toAppDto(request.getStatus()))
            .message(request.getMessage().getText())
            .requester(userMapper.toSummaryAppDto(request.getRequester().getUser()))
            .createdAt(request.getCreatedAt());

    // optional fields
    for (RequestFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case CAPABILITIES ->
                requestDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return requestDto.build();
  }

  private <B extends RequestDto.Builder<B>> @Nonnull RequestDto doToAppDto(
      @Nonnull RequestEntityDto entityDto) {
    final B requestDtoBuilder =
        switch (entityDto) {
          case AssignmentProgressReviewRequestEntityDto assignmentProgressReviewRequestEntityDto ->
              CDI.current()
                  .select(AssignmentProgressReviewRequestMapper.class)
                  .get()
                  .toAppDtoBuilder(assignmentProgressReviewRequestEntityDto);
          case TaskAssignmentRequestEntityDto taskAssignmentRequestEntityDto ->
              CDI.current()
                  .select(TaskAssignmentRequestMapper.class)
                  .get()
                  .toAppDtoBuilder(taskAssignmentRequestEntityDto);
          case TeamJoinRequestEntityDto teamJoinRequestEntityDto ->
              CDI.current()
                  .select(TeamJoinRequestMapper.class)
                  .get()
                  .toAppDtoBuilder(teamJoinRequestEntityDto);
          case TeamVerificationRequestEntityDto teamVerificationRequestEntityDto ->
              CDI.current()
                  .select(TeamVerificationRequestMapper.class)
                  .get()
                  .toAppDtoBuilder(teamVerificationRequestEntityDto);
        };
    return requestDtoBuilder
        .id(entityDto.requestId().toString())
        .spaceId(entityDto.spaceId().toString())
        .spaceName(entityDto.spaceName().getText())
        .status(requestStatusMapper.toAppDto(entityDto.status()))
        .message(entityDto.message().getText())
        .requester(userMapper.toSummaryAppDto(entityDto.requester()))
        .createdAt(entityDto.createdAt())
        .build();
  }
}
