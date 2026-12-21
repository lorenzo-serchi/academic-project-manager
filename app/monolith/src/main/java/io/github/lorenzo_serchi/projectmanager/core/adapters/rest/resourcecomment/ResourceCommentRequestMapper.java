/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification.resourceOfCommentHasId;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.command.ResourceCommentCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query.ResourceCommentFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query.ResourceCommentFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query.ResourceCommentFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query.ResourceCommentListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query.ResourceCommentSortRuleDto.ResourceCommentSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentSortRule.ResourceCommentSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentText;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class ResourceCommentRequestMapper {

  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;
  private final PaginationRequestMapper paginationRequestMapper;
  private final SortRuleMapper sortRuleMapper;

  @Inject
  ResourceCommentRequestMapper(
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper) {
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
    this.paginationRequestMapper = paginationRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
  }

  @Nonnull
  ResourceCommentCreationCommand toCreationCommand(
      @Nonnull ResourceCommentCreationRequest request, @Nonnull UserIdExt creatorUserId) {
    final ResourceIdExt resourceId =
        idMapper.toDomainThrowingOnInvalid(
            request.resourceId(), ResourceIdExt::of, ResourceException::ofNotFound);
    return ResourceCommentCreationCommand.newBuilder()
        .resourceId(resourceId)
        .text(ResourceCommentText.of(request.text()))
        .creatorUserId(creatorUserId)
        .build();
  }

  @Nonnull
  ResourceCommentUpdateCommand toUpdateCommand(
      @Nonnull ResourceCommentDto currentComment, @Nonnull JsonNode patch) {
    final var update =
        ResourceCommentUpdateCommand.newBuilder(ResourceCommentIdExt.of(currentComment.id()));
    jsonPatchUtil
        .applyMergePatch(ResourceCommentDto.class, currentComment, patch)
        .forEachChangedField(
            (fieldName, patchedComment) -> {
              switch (fieldName) {
                case ResourceCommentDto.TEXT_KEY ->
                    update.commentText(ResourceCommentText.of(patchedComment.text()));
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  ResourceCommentFetchQuery toFetchQuery(
      @Nonnull ResourceCommentFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  ResourceCommentFetchQuery toFetchQuery(@Nonnull String commentId) {
    return doToFetchQuery(ResourceCommentFetchRequest.ofDefault(commentId), null);
  }

  @Nonnull
  ResourceCommentFetchOptions toFetchOptions(
      @Nonnull ResourceCommentFetchOptionsDto fetchOptionsDto,
      @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  ResourceCommentListQuery toListQuery(@Nonnull ResourceCommentListRequest request) {
    final var query =
        ResourceCommentListQuery.newBuilder(
            paginationRequestMapper.toDomain(
                request.paginationOptions(), ResourceCommentCursor.class));

    // map filters
    if (request.resourceId() != null) {
      final ResourceIdExt resourceId =
          idMapper.toDomainOrNull(request.resourceId(), ResourceIdExt::of);
      if (resourceId != null) {
        query.andFilterBy(resourceOfCommentHasId(resourceId));
      }
    }

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(sortRuleMapper.toDomain(request.sortRules(), this::mapSortRule));
    }

    return query.build();
  }

  private @Nonnull ResourceCommentFetchQuery doToFetchQuery(
      @Nonnull ResourceCommentFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final ResourceCommentIdExt commentId =
        idMapper.toDomainThrowingOnInvalid(
            request.commentId(), ResourceCommentIdExt::of, ResourceCommentException::ofNotFound);
    return new ResourceCommentFetchQuery(
        commentId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull ResourceCommentFetchOptions doToFetchOptions(
      @Nonnull ResourceCommentFetchOptionsDto fetchOptionsDto,
      @Nullable UserIdExt requesterUserId) {
    return ResourceCommentFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull ResourceCommentSortRule mapSortRule(
      @Nonnull ResourceCommentSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final ResourceCommentSortField commentSortField =
        switch (sortFieldDto) {
          case CREATED_AT -> ResourceCommentSortField.CREATED_AT;
        };
    return new ResourceCommentSortRule(commentSortField, sortDirection);
  }

  private @Nonnull ResourceCommentFetchOptionalField mapFetchOptionalField(
      @Nonnull ResourceCommentFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CAPABILITIES -> ResourceCommentFetchOptionalField.CAPABILITIES;
    };
  }
}
