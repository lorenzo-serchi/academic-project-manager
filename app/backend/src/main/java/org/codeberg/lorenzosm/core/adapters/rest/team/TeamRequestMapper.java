/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.team;

import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.spaceOfTeamHasIdIn;
import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.teamIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.teamIsCreatedBefore;
import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.teamMemberFullNameContains;
import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.teamVerifiedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.userIsTeamLeader;
import static org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.userIsTeamMember;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.exceptions.RestException;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.rest.util.JsonPatchUtil;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;
import org.codeberg.lorenzosm.core.adapters.rest.team.dto.CreateTeamRequest;
import org.codeberg.lorenzosm.core.adapters.rest.team.dto.GetTeamRequest;
import org.codeberg.lorenzosm.core.adapters.rest.team.dto.ListTeamsRequest;
import org.codeberg.lorenzosm.core.adapters.rest.team.dto.TeamSortRuleDto.TeamSortFieldDto;
import org.codeberg.lorenzosm.core.application.dto.team.in.CreateTeamCommand;
import org.codeberg.lorenzosm.core.application.dto.team.in.GetTeamQuery;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamCursor;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSortRule;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSortRule.TeamSortField;
import org.codeberg.lorenzosm.core.application.dto.team.in.UpdateTeamCommand;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
class TeamRequestMapper {

  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper<Team, TeamCursor> paginationRequestMapper;
  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;

  TeamRequestMapper(
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper<Team, TeamCursor> paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  CreateTeamCommand toCommand(@Nonnull CreateTeamRequest request, @Nonnull UserId userId) {
    final SpaceId spaceId =
        idMapper.toDomainThrowingOnInvalid(
            request.spaceId(), SpaceId::of, SpaceNotFoundException::new);

    return CreateTeamCommand.newBuilder()
        .spaceId(spaceId)
        .discoverable(request.discoverable())
        .creatorPublishingConsent(request.creatorPublishingConsent())
        .creatorId(userId)
        .build();
  }

  @Nonnull
  UpdateTeamCommand toCommand(
      @Nonnull TeamDto existingTeam, @Nonnull JsonMergePatch jsonMergePatch) {
    final TeamDto desired =
        jsonPatchUtil.mergePatchDto(existingTeam, jsonMergePatch, TeamDto.class);

    var update = UpdateTeamCommand.newBuilder().teamId(TeamId.of(existingTeam.getId()));

    if (!Objects.equals(desired.getId(), existingTeam.getId())) {
      throw RestException.ofImmutableField(TeamDto.ID_KEY);
    }
    if (!Objects.equals(desired.getSpaceId(), existingTeam.getSpaceId())) {
      throw RestException.ofImmutableField(TeamDto.SPACE_ID_KEY);
    }
    if (!Objects.equals(desired.getMembers(), existingTeam.getMembers())) {
      throw RestException.ofImmutableField(TeamDto.MEMBERS_KEY);
    }
    if (!Objects.equals(desired.getMembersCount(), existingTeam.getMembersCount())) {
      throw RestException.ofImmutableField(TeamDto.MEMBERS_COUNT_KEY);
    }
    if (!Objects.equals(desired.getCreatedAt(), existingTeam.getCreatedAt())) {
      throw RestException.ofImmutableField(TeamDto.CREATED_AT_KEY);
    }
    if (!Objects.equals(desired.getLastActiveAt(), existingTeam.getLastActiveAt())) {
      throw RestException.ofImmutableField(TeamDto.LAST_ACTIVE_AT_KEY);
    }

    if (!Objects.equals(desired.getVerified(), existingTeam.getVerified())) {
      update.verified(desired.getVerified());
    }
    if (!Objects.equals(desired.getDiscoverable(), existingTeam.getDiscoverable())) {
      update.discoverable(desired.getDiscoverable());
    }

    return update.build();
  }

  @Nonnull
  GetTeamQuery toQuery(@Nonnull GetTeamRequest request) {
    final TeamId teamId;
    try {
      teamId = TeamId.of(request.teamId());
    } catch (InvalidEntityIdException e) {
      throw new TeamNotFoundException(request.teamId());
    }

    return new GetTeamQuery(teamId);
  }

  @Nullable
  Query<Team, TeamCursor> toQuery(@Nonnull ListTeamsRequest request, @Nullable UserId userId) {
    final var query =
        Query.newBuilder(
            paginationRequestMapper.toQuery(request.paginationRequest(), TeamCursor.class));

    // map filters
    final SpecificationBuilder<Team> filters = SpecificationBuilder.newBuilder();

    if (!request.spaceIds().isEmpty()) {
      final Set<SpaceId> spaceIds =
          idMapper.toDomainSkippingInvalid(request.spaceIds(), SpaceId::of);
      filters.and(spaceOfTeamHasIdIn(spaceIds));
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
        return null;
      }
    }
    if (request.requesterIsLeader() != null) {
      if (userId != null) {
        filters.and(userIsTeamLeader(userId));
      } else {
        return null;
      }
    }
    if (request.verified() != null) {
      filters.and(teamVerifiedStatusIs(request.verified()));
    }

    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRules<Team> sortRules =
          sortRuleMapper.toDomain(request.sortRules(), TeamSortFieldDto.class, this::mapSortRule);
      if (sortRules != null) {
        query.sortBy(sortRules);
      }
    }

    return query.build();
  }

  private @Nonnull FieldSortRule<Team> mapSortRule(
      @Nonnull TeamSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final TeamSortField teamSortField =
        switch (sortFieldDto) {
          case LAST_ACTIVE_AT -> TeamSortField.LAST_ACTIVE;
          case CREATED_AT -> TeamSortField.CREATED_AT;
        };
    return new TeamSortRule(teamSortField, sortDirection);
  }
}
