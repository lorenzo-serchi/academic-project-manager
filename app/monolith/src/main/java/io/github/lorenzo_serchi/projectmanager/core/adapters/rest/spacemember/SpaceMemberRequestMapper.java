/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberAvailableActiveAdvisoriesIsGreaterThanOrEqualTo;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberFullNameContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberJoinedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberJoinedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberLeaveStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberRoleIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberHasIdIn;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions.RestException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.command.SpaceMemberCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberListOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberSortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberSortRuleDto.SpaceMemberSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberSortRule.SpaceMemberSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceRoleDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.SpaceRoleMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class SpaceMemberRequestMapper {

  private final SpaceRoleMapper spaceRoleMapper;
  private final IdMapper idMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final SortRuleMapper sortRuleMapper;
  private final JsonPatchUtil jsonPatchUtil;

  @Inject
  SpaceMemberRequestMapper(
      @Nonnull SpaceRoleMapper spaceRoleMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.spaceRoleMapper = spaceRoleMapper;
    this.idMapper = idMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  SpaceMemberCreationCommand toCreationCommand(
      @Nonnull SpaceMemberCreationRequest request, @Nonnull UserIdExt userId) {
    return SpaceMemberCreationCommand.newBuilder()
        .spaceId(
            idMapper.toDomainThrowingOnInvalid(
                request.spaceId(), SpaceIdExt::of, SpaceMemberException::ofNotFound))
        .userId(userId)
        .role(
            spaceRoleMapper.toDomain(
                switch (request.role()) {
                  case ADVISOR -> SpaceRoleDto.ADVISOR;
                  case CANDIDATE -> SpaceRoleDto.CANDIDATE;
                }))
        .activeAdvisoriesLimit(request.activeAdvisoriesLimit())
        .password(request.password())
        .build();
  }

  @Nonnull
  SpaceMemberUpdateCommand toUpdateCommand(
      @Nonnull SpaceMemberDto currentSpaceMember, @Nonnull JsonNode patch) {
    var update = SpaceMemberUpdateCommand.newBuilder(SpaceMemberIdExt.of(currentSpaceMember.id()));
    jsonPatchUtil
        .applyMergePatch(SpaceMemberDto.class, currentSpaceMember, patch)
        .forEachChangedField(
            (fieldName, patchedSpaceMember) -> {
              switch (fieldName) {
                case SpaceMemberDto.LEFT_AT_KEY -> {
                  if (patchedSpaceMember.leftAt() != null) {
                    throw RestException.ofFieldCannotBeSetToNull(SpaceMemberDto.LEFT_AT_KEY);
                  }
                  update.clearLeftAt();
                }
                case SpaceMemberDto.ACTIVE_ADVISORIES_LIMIT_KEY -> {
                  // ensure there was no attempt to set it to null
                  if (patch.get(fieldName).isNull()) {
                    throw RestException.ofFieldCannotBeSetToNull(fieldName);
                  }
                  final int patchedActiveAdvisoriesLimit =
                      // since the field changed, it could never be null
                      Objects.requireNonNull(patchedSpaceMember.activeAdvisoriesLimit());
                  update.activeAdvisoriesLimit(patchedActiveAdvisoriesLimit);
                }
                case SpaceMemberDto.ABOUT_KEY -> {
                  final SpaceMemberAbout patchedAbout =
                      // since the (optional) field changed, it could never be null
                      Objects.requireNonNull(patchedSpaceMember.about())
                          .map(SpaceMemberAbout::of)
                          .get();
                  update.about(patchedAbout);
                }
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  SpaceMemberFetchQuery toFetchQuery(@Nonnull String spaceMemberId) {
    return doToFetchQuery(SpaceMemberFetchRequest.ofDefault(spaceMemberId), null);
  }

  @Nonnull
  SpaceMemberFetchQuery toFetchQuery(
      @Nonnull SpaceMemberFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  SpaceMemberFetchOptions toFetchOptions(
      @Nonnull SpaceMemberFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  SpaceMemberListQuery toListQuery(@Nonnull SpaceMemberListRequest request) {
    final var query =
        SpaceMemberListQuery.newBuilder(
            paginationRequestMapper.toDomain(request.paginationOptions(), SpaceMemberCursor.class));

    // map filters
    final Builder<SpaceMember> filters = Specification.newBuilder();

    if (request.fullNameContains() != null) {
      filters.and(spaceMemberFullNameContains(request.fullNameContains()));
    }
    if (request.role() != null) {
      final SpaceRole spaceRole = spaceRoleMapper.toDomain(request.role());
      filters.and(spaceMemberRoleIs(spaceRole));
    }
    if (!request.spaceIds().isEmpty()) {
      final Set<SpaceIdExt> spaceIds =
          idMapper.toDomainSkippingInvalid(request.spaceIds(), SpaceIdExt::of);
      filters.and(spaceOfTheSpaceMemberHasIdIn(spaceIds));
    }
    if (request.availableActiveAdvisoriesGreaterThanOrEqualTo() != null) {
      filters.and(
          spaceMemberAvailableActiveAdvisoriesIsGreaterThanOrEqualTo(
              request.availableActiveAdvisoriesGreaterThanOrEqualTo()));
    }
    if (request.joinedBefore() != null) {
      filters.and(spaceMemberJoinedBefore(request.joinedBefore()));
    }
    if (request.joinedAfterOrAt() != null) {
      filters.and(spaceMemberJoinedAfterOrAt(request.joinedAfterOrAt()));
    }
    if (request.hasLeft() != null) {
      filters.and(spaceMemberLeaveStatusIs(request.hasLeft()));
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(doMapSortRules(request.sortRules()));
    }

    // map optional fields
    query.fieldsToInclude(
        request.fieldsToInclude().stream()
            .map(this::mapListOptionalField)
            .collect(Collectors.toSet()));

    return query.build();
  }

  private @Nonnull SpaceMemberFetchQuery doToFetchQuery(
      @Nonnull SpaceMemberFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final SpaceMemberIdExt spaceMemberId =
        idMapper.toDomainThrowingOnInvalid(
            request.spaceMemberId(), SpaceMemberIdExt::of, SpaceMemberException::ofNotFound);
    return new SpaceMemberFetchQuery(
        spaceMemberId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull SpaceMemberFetchOptions doToFetchOptions(
      @Nonnull SpaceMemberFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return SpaceMemberFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .requesterUserId(requesterUserId)
        .build();
  }

  public @Nonnull List<SpaceMemberSortRule> mapSortRules(
      @Nonnull List<SpaceMemberSortRuleDto> sortRules) {
    return doMapSortRules(sortRules);
  }

  private @Nonnull List<SpaceMemberSortRule> doMapSortRules(
      @Nonnull List<SpaceMemberSortRuleDto> sortRules) {
    return sortRuleMapper.toDomain(sortRules, this::mapSortRule);
  }

  private @Nonnull SpaceMemberSortRule mapSortRule(
      @Nonnull SpaceMemberSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final SpaceMemberSortField spaceMemberSortField =
        switch (sortFieldDto) {
          case LAST_NAME -> SpaceMemberSortField.LAST_NAME;
          case JOINED_AT -> SpaceMemberSortField.JOINED_AT;
        };
    return new SpaceMemberSortRule(spaceMemberSortField, sortDirection);
  }

  private @Nonnull SpaceMemberFetchOptionalField mapFetchOptionalField(
      @Nonnull SpaceMemberFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case USER -> SpaceMemberFetchOptionalField.USER;
      case SPACE_ID -> SpaceMemberFetchOptionalField.SPACE_ID;
      case ABOUT -> SpaceMemberFetchOptionalField.ABOUT;
      case CAPABILITIES -> SpaceMemberFetchOptionalField.CAPABILITIES;
    };
  }

  private @Nonnull SpaceMemberListOptionalField mapListOptionalField(
      @Nonnull SpaceMemberListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case USER -> SpaceMemberListOptionalField.USER;
      case SPACE_ID -> SpaceMemberListOptionalField.SPACE_ID;
      case ABOUT -> SpaceMemberListOptionalField.ABOUT;
    };
  }
}
