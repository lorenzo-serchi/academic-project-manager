/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.inbox;

import static org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification.typeOfTheUpdateIs;
import static org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification.updateIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification.updateIsCreatedBefore;
import static org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification.updateSeenStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSpecification.userHasId;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.inbox.dto.ListUpdatesRequest;
import org.codeberg.lorenzosm.core.adapters.rest.inbox.dto.UpdateSortRuleDto.UpdateSortFieldDto;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSortRule;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSortRule.UpdateSortField;
import org.codeberg.lorenzosm.core.application.mappers.UpdateTypeMapper;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
class InboxRequestMapper {

  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final IdMapper idMapper;
  private final UpdateTypeMapper updateTypeMapper;

  InboxRequestMapper(
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull UpdateTypeMapper updateTypeMapper) {
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.updateTypeMapper = updateTypeMapper;
  }

  @Nonnull
  Query<Update> toQuery(@Nonnull ListUpdatesRequest request, @Nonnull UserId userId) {
    final var query = Query.<Update>newBuilder();

    // map filters
    final SpecificationBuilder<Update> filters = SpecificationBuilder.newBuilder();

    filters.and(userHasId(userId));

    if (request.type() != null) {
      final UpdateType type = updateTypeMapper.toDomain(request.type());
      filters.and(typeOfTheUpdateIs(type));
    }
    if (request.seen() != null) {
      filters.and(updateSeenStatusIs(request.seen()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(updateIsCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (request.createdBefore() != null) {
      filters.and(updateIsCreatedBefore(request.createdBefore()));
    }

    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRule<Update> sortRule =
          sortRuleMapper.toDomain(request.sortRules(), UpdateSortFieldDto.class, this::mapSortRule);
      if (sortRule != null) {
        query.sortBy(sortRule);
      }
    }

    // map pagination
    final Pagination pagination = paginationRequestMapper.toQuery(request.paginationRequest());
    query.pagination(pagination);

    return query.build();
  }

  private @Nonnull SingletonSortRule<Update> mapSortRule(
      @Nonnull UpdateSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final UpdateSortField updateSortField =
        switch (sortFieldDto) {
          case CREATED_AT -> UpdateSortField.CREATED_AT;
        };
    return new UpdateSortRule(updateSortField, sortDirection);
  }

  public UpdateTypeMapper getUpdateTypeMapper() {
    return updateTypeMapper;
  }
}
