/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourceaction;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.actionOccurredAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.actionTypeIsIn;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourceaction.dto.ResourceActionListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourceaction.dto.ResourceActionSortRuleDto.ResourceActionSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionSortRule.ResourceActionSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.ResourceActionTypeMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionType;

@Dependent
public class ResourceActionRequestMapper {

  private final ResourceActionTypeMapper resourceActionTypeMapper;
  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper paginationRequestMapper;

  @Inject
  ResourceActionRequestMapper(
      @Nonnull ResourceActionTypeMapper resourceActionTypeMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper) {
    this.resourceActionTypeMapper = resourceActionTypeMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
  }

  @Nonnull
  ResourceActionListQuery toListQuery(@Nonnull ResourceActionListRequest request) {
    final var query =
        ResourceActionListQuery.newBuilder(
            paginationRequestMapper.toDomain(
                request.paginationOptions(), ResourceActionCursor.class));

    // map filters
    final Specification.Builder<ResourceAction> filters = Specification.newBuilder();

    if (!request.typeIn().isEmpty()) {
      final Set<ResourceActionType> types =
          request.typeIn().stream()
              .map(resourceActionTypeMapper::toDomain)
              .collect(Collectors.toSet());
      filters.and(actionTypeIsIn(types));
    }
    if (request.occurredAfterOrAt() != null) {
      filters.and(actionOccurredAfterOrAt(request.occurredAfterOrAt()));
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(sortRuleMapper.toDomain(request.sortRules(), this::mapSortRule));
    }

    return query.build();
  }

  private @Nonnull ResourceActionSortRule mapSortRule(
      @Nonnull ResourceActionSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final ResourceActionSortField resourceActionSortField =
        switch (sortFieldDto) {
          case TIMESTAMP -> ResourceActionSortField.TIMESTAMP;
        };
    return new ResourceActionSortRule(resourceActionSortField, sortDirection);
  }
}
