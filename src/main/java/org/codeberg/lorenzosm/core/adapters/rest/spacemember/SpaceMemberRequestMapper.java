/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.spacemember;

import static org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.spaceMemberFullNameContains;
import static org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.spaceMemberHasAvailableAdvisableTasks;
import static org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.spaceMemberHasRole;
import static org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.spaceMemberJoinedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.spaceMemberJoinedBefore;
import static org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSpecification.spaceOfTheSpaceMemberHasId;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.errormappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;
import org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto.CreateSpaceMemberRequest;
import org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto.GetSpaceMemberRequest;
import org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto.ListSpaceMembersRequest;
import org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto.SpaceMemberSortRuleDto.SpaceMemberSortFieldDto;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceRoleDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.CreateSpaceMemberCommand;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.GetSpaceMemberQuery;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSortRule;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSortRule.SpaceMemberSortField;
import org.codeberg.lorenzosm.core.application.mappers.SpaceRoleMapper;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
class SpaceMemberRequestMapper {

  private final SpaceRoleMapper spaceRoleMapper;
  private final IdMapper idMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final SortRuleMapper sortRuleMapper;

  @Inject
  SpaceMemberRequestMapper(
      @Nonnull SpaceRoleMapper spaceRoleMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper) {
    this.spaceRoleMapper = spaceRoleMapper;
    this.idMapper = idMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
  }

  @Nonnull
  CreateSpaceMemberCommand toCommand(
      @Nonnull CreateSpaceMemberRequest request, @Nonnull UserId userId) {
    final SpaceId spaceId;
    try {
      spaceId = SpaceId.of(request.spaceId());
    } catch (InvalidEntityIdException e) {
      throw new SpaceNotFoundException(request.spaceId());
    }

    final SpaceRoleDto spaceRoleDto = switch (request.role()){
      case ADVISOR -> SpaceRoleDto.ADVISOR;
      case CANDIDATE -> SpaceRoleDto.CANDIDATE;
    };

    return CreateSpaceMemberCommand.newBuilder()
        .spaceId(spaceId)
        .role(spaceRoleMapper.toDomain(spaceRoleDto))
        .maxAdvisableTasks(request.maxAdvisableTasks())
        .password(request.password())
        .userId(userId)
        .build();
  }

  @Nonnull
  GetSpaceMemberQuery toQuery(@Nonnull GetSpaceMemberRequest request) {
    final SpaceMemberId spaceMemberId;
    try {
      spaceMemberId = SpaceMemberId.of(request.spaceMemberId());
    } catch (InvalidEntityIdException e) {
      throw new SpaceMemberNotFoundException(request.spaceMemberId());
    }

    return new GetSpaceMemberQuery(spaceMemberId);
  }

  @Nonnull
  Query<SpaceMember> toQuery(@Nonnull ListSpaceMembersRequest request) {
    final var query = Query.<SpaceMember>newBuilder();

    // map filters
    final SpecificationBuilder<SpaceMember> filters = SpecificationBuilder.newBuilder();

    if (request.fullNameContains() != null) {
      filters.and(spaceMemberFullNameContains(request.fullNameContains()));
    }
    if (request.role() != null) {
      final SpaceRole spaceRole = spaceRoleMapper.toDomain(request.role());
      filters.and(spaceMemberHasRole(spaceRole));
    }
    if (!request.spaceIds().isEmpty()) {
      final Set<SpaceId> spaceIds =
          idMapper.toDomainSkippingInvalid(request.spaceIds(), SpaceId::of);
      filters.and(spaceOfTheSpaceMemberHasId(spaceIds));
    }
    if (request.availableAdvisableTasksCount() != null) {
      filters.and(spaceMemberHasAvailableAdvisableTasks(request.availableAdvisableTasksCount()));
    }
    if (request.joinedBefore() != null) {
      filters.and(spaceMemberJoinedBefore(request.joinedBefore()));
    }
    if (request.joinedAfterOrAt() != null) {
      filters.and(spaceMemberJoinedAfterOrAt(request.joinedAfterOrAt()));
    }

    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRule<SpaceMember> sortRule =
          sortRuleMapper.toDomain(
              request.sortRules(), SpaceMemberSortFieldDto.class, this::mapSortRule);
      if (sortRule != null) {
        query.sortBy(sortRule);
      }
    }

    // map pagination
    final Pagination pagination = paginationRequestMapper.toQuery(request.paginationRequest());
    query.pagination(pagination);

    return query.build();
  }

  private @Nonnull SingletonSortRule<SpaceMember> mapSortRule(
      @Nonnull SpaceMemberSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final SpaceMemberSortField spaceMemberSortField =
        switch (sortFieldDto) {
          case LAST_NAME -> SpaceMemberSortField.LAST_NAME;
          case JOINED_AT -> SpaceMemberSortField.JOINED_AT;
        };
    return new SpaceMemberSortRule(spaceMemberSortField, sortDirection);
  }
}
