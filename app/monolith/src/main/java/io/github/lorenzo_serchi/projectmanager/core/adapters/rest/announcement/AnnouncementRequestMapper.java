/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementIsCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementMessageContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementTitleContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.spaceIdIs;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.command.AnnouncementCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query.AnnouncementFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query.AnnouncementFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query.AnnouncementFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query.AnnouncementListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query.AnnouncementSortRuleDto.AnnouncementSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command.AnnouncementCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command.AnnouncementUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementSortRule.AnnouncementSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class AnnouncementRequestMapper {

  private final IdMapper idMapper;
  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final JsonPatchUtil jsonPatchUtil;

  AnnouncementRequestMapper(
      @Nonnull IdMapper idMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.idMapper = idMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  AnnouncementCreationCommand toCreationCommand(@Nonnull AnnouncementCreationRequest request) {
    final SpaceIdExt spaceId =
        idMapper.toDomainThrowingOnInvalid(
            request.spaceId(), SpaceIdExt::of, SpaceException::ofNotFound);
    return AnnouncementCreationCommand.newBuilder()
        .spaceId(spaceId)
        .title(AnnouncementTitle.of(request.title()))
        .message(AnnouncementMessage.of(request.message()))
        .build();
  }

  @Nonnull
  AnnouncementUpdateCommand toUpdateCommand(
      @Nonnull AnnouncementDto currentAnnouncement, @Nonnull JsonNode patch) {
    var update =
        AnnouncementUpdateCommand.newBuilder(AnnouncementIdExt.of(currentAnnouncement.id()));
    jsonPatchUtil
        .applyMergePatch(AnnouncementDto.class, currentAnnouncement, patch)
        .forEachChangedField(
            (fieldName, patchedTeam) -> {
              switch (fieldName) {
                case AnnouncementDto.TITLE_KEY ->
                    update.title(AnnouncementTitle.of(patchedTeam.title()));
                case AnnouncementDto.MESSAGE_KEY ->
                    update.message(AnnouncementMessage.of(patchedTeam.message()));
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  AnnouncementFetchQuery toFetchQuery(@Nonnull String announcementId) {
    return doToFetchQuery(AnnouncementFetchRequest.ofDefault(announcementId), null);
  }

  @Nonnull
  AnnouncementFetchQuery toFetchQuery(
      @Nonnull AnnouncementFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  AnnouncementFetchOptions toFetchOptions(
      @Nonnull AnnouncementFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  AnnouncementListQuery toListQuery(@Nonnull AnnouncementListRequest request) {
    final var query =
        AnnouncementListQuery.newBuilder(
            paginationRequestMapper.toDomain(
                request.paginationOptions(), AnnouncementCursor.class));

    // map filters
    final Builder<Announcement> filters = Specification.newBuilder();

    if (request.spaceId() != null) {
      final SpaceIdExt spaceId = idMapper.toDomainOrNull(request.spaceId(), SpaceIdExt::of);
      if (spaceId != null) {
        filters.and(spaceIdIs(spaceId));
      }
    }
    if (request.titleContains() != null) {
      filters.and(announcementTitleContains(request.titleContains()));
    }
    if (request.messageContains() != null) {
      filters.and(announcementMessageContains(request.messageContains()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(announcementIsCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (request.createdBefore() != null) {
      filters.and(announcementIsCreatedBefore(request.createdBefore()));
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(sortRuleMapper.toDomain(request.sortRules(), this::mapSortRule));
    }

    return query.build();
  }

  private @Nonnull AnnouncementFetchQuery doToFetchQuery(
      @Nonnull AnnouncementFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final AnnouncementIdExt announcementId =
        idMapper.toDomainThrowingOnInvalid(
            request.announcementId(), AnnouncementIdExt::of, AnnouncementException::ofNotFound);
    return new AnnouncementFetchQuery(
        announcementId, toFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull AnnouncementFetchOptions doToFetchOptions(
      @Nonnull AnnouncementFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return AnnouncementFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull AnnouncementSortRule mapSortRule(
      @Nonnull AnnouncementSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final AnnouncementSortField announcementSortField =
        switch (sortFieldDto) {
          case CREATED_AT -> AnnouncementSortField.CREATED_AT;
        };
    return new AnnouncementSortRule(announcementSortField, sortDirection);
  }

  private @Nonnull AnnouncementFetchOptionalField mapFetchOptionalField(
      @Nonnull AnnouncementFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CAPABILITIES -> AnnouncementFetchOptionalField.CAPABILITIES;
    };
  }
}
