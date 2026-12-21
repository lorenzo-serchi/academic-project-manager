/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceDiscoverableStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIsCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceLockedStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceMatchesTextSearchQuery;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceNameContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceOrganizerUserIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.userIsMemberOfTheSpace;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.command.SpaceCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceCapabilityCategoryDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceListOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceSortRuleDto.SpaceSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceStatisticsFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCapabilitiesFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCapabilityCategory;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceSortRule.SpaceSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacestatistic.in.SpaceStatisticsFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType.SpaceStatisticCategory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class SpaceRequestMapper {

  private final PaginationRequestMapper paginationRequestMapper;
  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;
  private final SortRuleMapper sortRuleMapper;

  SpaceRequestMapper(
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil,
      @Nonnull SortRuleMapper sortRuleMapper) {
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
    this.sortRuleMapper = sortRuleMapper;
  }

  @Nonnull
  SpaceCreationCommand toCreationCommand(
      @Nonnull SpaceCreationRequest request, @Nonnull UserIdExt userId) {
    return SpaceCreationCommand.newBuilder()
        .name(SpaceName.of(request.name()))
        .description(SpaceDescription.of(request.description()))
        .locked(request.locked())
        .discoverable(request.discoverable())
        .candidatePassword(request.candidatePassword())
        .advisorPassword(request.advisorPassword())
        .creatorId(userId)
        .build();
  }

  @Nonnull
  SpaceUpdateCommand toUpdateCommand(@Nonnull SpaceDto currentSpace, @Nonnull JsonNode patch) {
    var update = SpaceUpdateCommand.newBuilder(SpaceIdExt.of(currentSpace.id()));
    jsonPatchUtil
        .applyMergePatch(SpaceDto.class, currentSpace, patch)
        .forEachChangedField(
            (fieldName, patchedSpace) -> {
              switch (fieldName) {
                case SpaceDto.NAME_KEY -> update.name(SpaceName.of(patchedSpace.name()));
                case SpaceDto.DESCRIPTION_KEY ->
                    update.description(SpaceDescription.of(patchedSpace.description()));
                case SpaceDto.LOCKED_KEY -> update.locked(patchedSpace.locked());
                case SpaceDto.DISCOVERABLE_KEY -> update.discoverable(patchedSpace.discoverable());
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  SpaceFetchQuery toFetchQuery(@Nonnull String spaceId) {
    return doToFetchQuery(SpaceFetchRequest.ofDefault(spaceId), null);
  }

  @Nonnull
  SpaceFetchQuery toFetchQuery(
      @Nonnull SpaceFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  SpaceFetchOptions toFetchOptions(
      @Nonnull SpaceFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  Optional<SpaceListQuery> toListQuery(
      @Nonnull SpaceListRequest request, @Nullable UserIdExt userId) {
    final var query =
        SpaceListQuery.newBuilder(
                paginationRequestMapper.toDomain(request.paginationOptions(), SpaceCursor.class))
            .descriptionSummaryCutoff(request.listOptions().descriptionSummaryCutoff())
            .descriptionHeadlineOptions(
                HeadlineOptions.newBuilder()
                    .minWords(request.listOptions().descriptionHeadlineMinWords())
                    .maxWords(request.listOptions().descriptionHeadlineMaxWords())
                    .maxFragments(request.listOptions().descriptionHeadlineMaxFragments())
                    .build())
            .memberUserId(userId);

    // map search query
    if (request.textSearchQuery() != null) {
      query
          .textSearchQuery(request.textSearchQuery())
          .andFilterBy(spaceMatchesTextSearchQuery(request.textSearchQuery()))
          .sortBy(new TextSearchRelevanceSortRule(request.textSearchQuery(), SortDirection.DESC));
    }

    // map filters
    final Builder<Space> filters = Specification.newBuilder();

    if (request.nameContains() != null) {
      filters.and(spaceNameContains(request.nameContains()));
    }
    if (request.createdBefore() != null) {
      filters.and(spaceIsCreatedBefore(request.createdBefore()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(spaceIsCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (!request.organizerUserIdIn().isEmpty()) {
      final Set<UserIdExt> ids =
          idMapper.toDomainSkippingInvalid(request.organizerUserIdIn(), UserIdExt::of);
      filters.and(spaceOrganizerUserIdIsIn(ids));
    }
    if (request.requesterIsMember() != null) {
      final boolean requesterIsMember = request.requesterIsMember();
      if (userId != null) {
        filters.and(
            requesterIsMember
                ? userIsMemberOfTheSpace(userId)
                : userIsMemberOfTheSpace(userId).negate());
      } else if (requesterIsMember) {
        // anonymous user couldn't have joined any space
        return Optional.empty();
      }
    }
    if (request.locked() != null) {
      filters.and(spaceLockedStatusIs(request.locked()));
    }
    if (request.discoverable() != null) {
      filters.and(spaceDiscoverableStatusIs(request.discoverable()));
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(sortRuleMapper.toDomain(request.sortRules(), this::mapSortRule));
    }

    // map optional fields
    query.fieldsToInclude(
        request.listOptions().fieldsToInclude().stream()
            .map(this::mapListOptionalField)
            .collect(Collectors.toSet()));

    return Optional.of(query.build());
  }

  @Nonnull
  SpaceCapabilitiesFetchQuery toCapabilitiesFetchQuery(
      @Nonnull String spaceIdString,
      @Nullable UserIdExt userId,
      @Nonnull Set<SpaceCapabilityCategoryDto> categoriesToInclude) {
    return new SpaceCapabilitiesFetchQuery(
        idMapper.toDomainThrowingOnInvalid(
            spaceIdString, SpaceIdExt::of, SpaceException::ofNotFound),
        userId,
        categoriesToInclude.stream()
            .map(
                categoryDto ->
                    switch (categoryDto) {
                      case MEMBERSHIP -> SpaceCapabilityCategory.MEMBERSHIP;
                      case UPDATE -> SpaceCapabilityCategory.UPDATE;
                      case LABEL -> SpaceCapabilityCategory.LABEL;
                      case TASK -> SpaceCapabilityCategory.TASK;
                      case TEAM -> SpaceCapabilityCategory.TEAM;
                      case ANNOUNCEMENT -> SpaceCapabilityCategory.ANNOUNCEMENT;
                      case FAQ -> SpaceCapabilityCategory.FAQ;
                    })
            .collect(Collectors.toSet()));
  }

  @Nonnull
  SpaceStatisticsFetchQuery toStatisticsFetchQuery(
      @Nonnull String spaceIdString, @Nonnull SpaceStatisticsFetchRequest request) {
    return new SpaceStatisticsFetchQuery(
        idMapper.toDomainThrowingOnInvalid(
            spaceIdString, SpaceIdExt::of, SpaceException::ofNotFound),
        request.categoriesToInclude().stream()
            .map(
                c ->
                    switch (c) {
                      case ANNOUNCEMENT -> SpaceStatisticCategory.ANNOUNCEMENT;
                      case LABEL -> SpaceStatisticCategory.LABEL;
                      case MEMBER -> SpaceStatisticCategory.MEMBER;
                      case FAQ -> SpaceStatisticCategory.FAQ;
                      case TASK -> SpaceStatisticCategory.TASK;
                      case TEAM -> SpaceStatisticCategory.TEAM;
                      case ASSIGNMENT -> SpaceStatisticCategory.ASSIGNMENT;
                    })
            .collect(Collectors.toSet()));
  }

  private @Nonnull SpaceFetchQuery doToFetchQuery(
      @Nonnull SpaceFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final SpaceIdExt spaceId =
        idMapper.toDomainThrowingOnInvalid(
            request.spaceId(), SpaceIdExt::of, SpaceException::ofNotFound);
    return new SpaceFetchQuery(spaceId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull SpaceFetchOptions doToFetchOptions(
      @Nonnull SpaceFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return SpaceFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull SpaceSortRule mapSortRule(
      @Nonnull SpaceSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final SpaceSortField spaceSortField =
        switch (sortFieldDto) {
          case NAME -> SpaceSortField.NAME;
          case CREATED_AT -> SpaceSortField.CREATED_AT;
          case MEMBERS_COUNT -> SpaceSortField.MEMBERS_COUNT;
        };
    return new SpaceSortRule(spaceSortField, sortDirection);
  }

  private @Nonnull SpaceFetchOptionalField mapFetchOptionalField(
      @Nonnull SpaceFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case MEMBERSHIP -> SpaceFetchOptionalField.MEMBERSHIP;
      case ORGANIZER -> SpaceFetchOptionalField.ORGANIZER;
      case PREFERENCES -> SpaceFetchOptionalField.PREFERENCES;
      case MEMBERSHIP_CAPABILITIES -> SpaceFetchOptionalField.MEMBERSHIP_CAPABILITIES;
      case UPDATE_CAPABILITIES -> SpaceFetchOptionalField.UPDATE_CAPABILITIES;
      case LABEL_CAPABILITIES -> SpaceFetchOptionalField.LABEL_CAPABILITIES;
      case TASK_CAPABILITIES -> SpaceFetchOptionalField.TASK_CAPABILITIES;
      case TEAM_CAPABILITIES -> SpaceFetchOptionalField.TEAM_CAPABILITIES;
      case ANNOUNCEMENT_CAPABILITIES -> SpaceFetchOptionalField.ANNOUNCEMENT_CAPABILITIES;
      case FAQ_CAPABILITIES -> SpaceFetchOptionalField.FAQ_CAPABILITIES;
      case ANNOUNCEMENT_STATS -> SpaceFetchOptionalField.ANNOUNCEMENT_STATS;
      case LABEL_STATS -> SpaceFetchOptionalField.LABEL_STATS;
      case MEMBER_STATS -> SpaceFetchOptionalField.MEMBER_STATS;
      case FAQ_STATS -> SpaceFetchOptionalField.FAQ_STATS;
      case TASK_STATS -> SpaceFetchOptionalField.TASK_STATS;
      case TEAM_STATS -> SpaceFetchOptionalField.TEAM_STATS;
      case ASSIGNMENT_STATS -> SpaceFetchOptionalField.ASSIGNMENT_STATS;
    };
  }

  private @Nonnull SpaceListOptionalField mapListOptionalField(
      @Nonnull SpaceListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case MEMBERSHIP -> SpaceListOptionalField.MEMBERSHIP;
      case ORGANIZER -> SpaceListOptionalField.ORGANIZER;
      case PREFERENCES -> SpaceListOptionalField.PREFERENCES;
      case ANNOUNCEMENT_STATS -> SpaceListOptionalField.ANNOUNCEMENT_STATS;
      case LABEL_STATS -> SpaceListOptionalField.LABEL_STATS;
      case MEMBER_STATS -> SpaceListOptionalField.MEMBER_STATS;
      case FAQ_STATS -> SpaceListOptionalField.FAQ_STATS;
      case TASK_STATS -> SpaceListOptionalField.TASK_STATS;
      case TEAM_STATS -> SpaceListOptionalField.TEAM_STATS;
      case ASSIGNMENT_STATS -> SpaceListOptionalField.ASSIGNMENT_STATS;
    };
  }
}
