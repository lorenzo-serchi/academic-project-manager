/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamMemberJoinedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamMemberJoinedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamOfTheTeamMemberHasIdIn;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberListOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberSortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberSortRuleDto.TeamMemberSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.command.TeamMemberUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberSortRule.TeamMemberSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class TeamMemberRequestMapper {

  private final IdMapper idMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final SortRuleMapper sortRuleMapper;
  private final JsonPatchUtil jsonPatchUtil;

  @Inject
  TeamMemberRequestMapper(
      @Nonnull IdMapper idMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.idMapper = idMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  TeamMemberUpdateCommand toUpdateCommand(
      @Nonnull TeamMemberDto currentTeamMember, @Nonnull JsonNode patch) {
    var update = TeamMemberUpdateCommand.newBuilder(TeamMemberIdExt.of(currentTeamMember.id()));
    jsonPatchUtil
        .applyMergePatch(TeamMemberDto.class, currentTeamMember, patch)
        .forEachChangedField(
            (fieldName, patchedTeamMember) -> {
              if (fieldName.equals(TeamMemberDto.PUBLISHING_CONSENT_KEY)) {
                update.publishingConsent(patchedTeamMember.publishingConsent());
              } else {
                throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  TeamMemberFetchQuery toFetchQuery(@Nonnull String teamMemberId) {
    return doToFetchQuery(TeamMemberFetchRequest.ofDefault(teamMemberId), null);
  }

  @Nonnull
  TeamMemberFetchQuery toFetchQuery(
      @Nonnull TeamMemberFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  TeamMemberFetchOptions toFetchOptions(
      @Nonnull TeamMemberFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  TeamMemberListQuery toListQuery(@Nonnull TeamMemberListRequest request) {
    final var query =
        TeamMemberListQuery.newBuilder(
            paginationRequestMapper.toDomain(request.paginationOptions(), TeamMemberCursor.class));

    // map filters
    final Builder<TeamMember> filters = Specification.newBuilder();

    if (!request.teamIds().isEmpty()) {
      final Set<TeamIdExt> teamIds =
          idMapper.toDomainSkippingInvalid(request.teamIds(), TeamIdExt::of);
      filters.and(teamOfTheTeamMemberHasIdIn(teamIds));
    }
    if (request.joinedBefore() != null) {
      filters.and(teamMemberJoinedBefore(request.joinedBefore()));
    }
    if (request.joinedAfterOrAt() != null) {
      filters.and(teamMemberJoinedAfterOrAt(request.joinedAfterOrAt()));
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(mapSortRules(request.sortRules()));
    }

    // map optional fields
    query.fieldsToInclude(
        request.fieldsToInclude().stream()
            .map(this::mapListOptionalField)
            .collect(Collectors.toSet()));

    return query.build();
  }

  private @Nonnull TeamMemberFetchQuery doToFetchQuery(
      @Nonnull TeamMemberFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final TeamMemberIdExt teamMemberId =
        idMapper.toDomainThrowingOnInvalid(
            request.teamMemberId(), TeamMemberIdExt::of, TeamMemberException::ofNotFound);
    return new TeamMemberFetchQuery(
        teamMemberId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull TeamMemberFetchOptions doToFetchOptions(
      @Nonnull TeamMemberFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return TeamMemberFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .requesterUserId(requesterUserId)
        .build();
  }

  public @Nonnull List<TeamMemberSortRule> mapSortRules(
      @Nonnull List<TeamMemberSortRuleDto> sortRules) {
    return doMapSortRules(sortRules);
  }

  private @Nonnull List<TeamMemberSortRule> doMapSortRules(
      @Nonnull List<TeamMemberSortRuleDto> sortRules) {
    return sortRuleMapper.toDomain(sortRules, this::mapSortRule);
  }

  private @Nonnull TeamMemberSortRule mapSortRule(
      @Nonnull TeamMemberSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final TeamMemberSortField teamMemberSortField =
        switch (sortFieldDto) {
          case JOINED_AT -> TeamMemberSortField.JOINED_AT;
        };
    return new TeamMemberSortRule(teamMemberSortField, sortDirection);
  }

  private @Nonnull TeamMemberFetchOptionalField mapFetchOptionalField(
      @Nonnull TeamMemberFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case TEAM_ID -> TeamMemberFetchOptionalField.TEAM_ID;
      case CAPABILITIES -> TeamMemberFetchOptionalField.CAPABILITIES;
    };
  }

  private @Nonnull TeamMemberListOptionalField mapListOptionalField(
      @Nonnull TeamMemberListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case TEAM_ID -> TeamMemberListOptionalField.TEAM_ID;
    };
  }
}
