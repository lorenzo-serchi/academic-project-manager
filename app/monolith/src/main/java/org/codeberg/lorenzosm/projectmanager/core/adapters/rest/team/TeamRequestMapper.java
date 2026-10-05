/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.team;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamSpecification.spaceOfTheTeamHasIdIn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamSpecification.teamIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamSpecification.teamIsCreatedBefore;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamSpecification.teamMemberFullNameContains;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamSpecification.teamVerifiedStatusIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamSpecification.userIsLeaderOfTheTeam;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamSpecification.userIsTeamMember;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.exceptions.RestException;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.projectmanager.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.Builder;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.team.dto.in.command.TeamCreationRequest;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.team.dto.in.query.TeamFetchOptionalFieldDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.team.dto.in.query.TeamFetchOptionsDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.team.dto.in.query.TeamFetchRequest;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.team.dto.in.query.TeamListOptionalFieldDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.team.dto.in.query.TeamListRequest;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.team.dto.in.query.TeamSortRuleDto.TeamSortFieldDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.teammember.TeamMemberRequestMapper;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamListOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamSortRule;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamSortRule.TeamSortField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.out.TeamStatusDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.exceptions.SpaceException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class TeamRequestMapper {

  private final SortRuleMapper sortRuleMapper;
  private final TeamMemberRequestMapper teamMemberRequestMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;

  TeamRequestMapper(
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull TeamMemberRequestMapper teamMemberRequestMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.sortRuleMapper = sortRuleMapper;
    this.teamMemberRequestMapper = teamMemberRequestMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  TeamCreationCommand toCreationCommand(
      @Nonnull TeamCreationRequest request, @Nonnull UserIdExt userId) {
    return TeamCreationCommand.newBuilder()
        .spaceId(
            idMapper.toDomainThrowingOnInvalid(
                request.spaceId(), SpaceIdExt::of, SpaceException::ofNotFound))
        .discoverable(request.discoverable())
        .creatorPublishingConsent(request.creatorPublishingConsent())
        .creatorUserId(userId)
        .build();
  }

  @Nonnull
  TeamUpdateCommand toUpdateCommand(@Nonnull TeamDto currentTeam, @Nonnull JsonNode patch) {
    var update = TeamUpdateCommand.newBuilder(TeamIdExt.of(currentTeam.id()));
    jsonPatchUtil
        .applyMergePatch(TeamDto.class, currentTeam, patch)
        .forEachChangedField(
            (fieldName, patchedTeam) -> {
              switch (fieldName) {
                case TeamDto.STATUS_KEY -> {
                  if (patchedTeam.status() != TeamStatusDto.VERIFIED
                      && patchedTeam.status() != TeamStatusDto.UNVERIFIED) {
                    throw RestException.ofFieldCannotBeSetToValue(fieldName, patchedTeam.status());
                  }
                  update.verified(patchedTeam.status() == TeamStatusDto.VERIFIED);
                }
                case TeamDto.DISCOVERABLE_KEY -> update.discoverable(patchedTeam.discoverable());
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  TeamFetchQuery toFetchQuery(@Nonnull String teamId) {
    return doToFetchQuery(TeamFetchRequest.ofDefault(teamId), null);
  }

  @Nonnull
  TeamFetchQuery toFetchQuery(
      @Nonnull TeamFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  TeamFetchOptions toFetchOptions(
      @Nonnull TeamFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  Optional<TeamListQuery> toListQuery(
      @Nonnull TeamListRequest request, @Nullable UserIdExt userId) {
    final var query =
        TeamListQuery.newBuilder(
                paginationRequestMapper.toDomain(request.paginationOptions(), TeamCursor.class))
            .teamMembersLimit(request.listOptions().teamMembersLimit())
            .teamMembersSortRules(
                teamMemberRequestMapper.mapSortRules(request.listOptions().teamMembersSortRules()));

    // map filters
    final Builder<Team> filters = Specification.newBuilder();

    if (!request.spaceIds().isEmpty()) {
      final Set<SpaceIdExt> spaceIds =
          idMapper.toDomainSkippingInvalid(request.spaceIds(), SpaceIdExt::of);
      filters.and(spaceOfTheTeamHasIdIn(spaceIds));
    }
    if (request.memberFullNameContains() != null) {
      filters.and(teamMemberFullNameContains(request.memberFullNameContains()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(teamIsCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (request.createdBefore() != null) {
      filters.and(teamIsCreatedBefore(request.createdBefore()));
    }
    if (request.requesterIsMember() != null) {
      if (userId != null) {
        filters.and(userIsTeamMember(userId));
      } else {
        return Optional.empty();
      }
    }
    if (request.requesterIsLeader() != null) {
      if (userId != null) {
        filters.and(userIsLeaderOfTheTeam(userId));
      } else {
        return Optional.empty();
      }
    }
    if (request.verified() != null) {
      filters.and(teamVerifiedStatusIs(request.verified()));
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

  private @Nonnull TeamFetchQuery doToFetchQuery(
      @Nonnull TeamFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final TeamIdExt teamId =
        idMapper.toDomainThrowingOnInvalid(
            request.teamId(), TeamIdExt::of, TeamException::ofNotFound);
    return new TeamFetchQuery(teamId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull TeamFetchOptions doToFetchOptions(
      @Nonnull TeamFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return TeamFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .teamMembersLimit(fetchOptionsDto.teamMembersLimit())
        .teamMembersSortRules(
            teamMemberRequestMapper.mapSortRules(fetchOptionsDto.teamMembersSortRules()))
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull TeamSortRule mapSortRule(
      @Nonnull TeamSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final TeamSortField teamSortField =
        switch (sortFieldDto) {
          case LAST_ACTIVE_AT -> TeamSortField.LAST_ACTIVE;
          case CREATED_AT -> TeamSortField.CREATED_AT;
          case MEMBERS_COUNT -> TeamSortField.MEMBERS_COUNT;
        };
    return new TeamSortRule(teamSortField, sortDirection);
  }

  private @Nonnull TeamFetchOptionalField mapFetchOptionalField(
      @Nonnull TeamFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case PUBLISHING_CONSENT -> TeamFetchOptionalField.PUBLISHING_CONSENT;
      case SPACE_ID -> TeamFetchOptionalField.SPACE_ID;
      case SPACE_NAME -> TeamFetchOptionalField.SPACE_NAME;
      case MEMBERS -> TeamFetchOptionalField.MEMBERS;
      case ASSIGNMENT -> TeamFetchOptionalField.ASSIGNMENT;
      case CAPABILITIES -> TeamFetchOptionalField.CAPABILITIES;
    };
  }

  private @Nonnull TeamListOptionalField mapListOptionalField(
      @Nonnull TeamListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case PUBLISHING_CONSENT -> TeamListOptionalField.PUBLISHING_CONSENT;
      case SPACE_ID -> TeamListOptionalField.SPACE_ID;
      case SPACE_NAME -> TeamListOptionalField.SPACE_NAME;
      case MEMBERS -> TeamListOptionalField.MEMBERS;
      case ASSIGNMENT -> TeamListOptionalField.ASSIGNMENT;
    };
  }
}
