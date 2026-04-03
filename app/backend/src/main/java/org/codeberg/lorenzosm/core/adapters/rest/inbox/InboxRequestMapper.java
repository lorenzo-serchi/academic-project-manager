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

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Objects;
import org.codeberg.lorenzosm.common.adapters.rest.exceptions.RestException;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.rest.util.JsonPatchUtil;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.adapters.rest.inbox.dto.ListUpdatesRequest;
import org.codeberg.lorenzosm.core.adapters.rest.inbox.dto.UpdateSortRuleDto.UpdateSortFieldDto;
import org.codeberg.lorenzosm.core.application.dto.update.in.ChangeUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateCursor;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSortRule;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSortRule.UpdateSortField;
import org.codeberg.lorenzosm.core.application.dto.update.out.UpdateDto;
import org.codeberg.lorenzosm.core.application.mappers.UpdateTypeMapper;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.inbox.UpdateId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
class InboxRequestMapper {

  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper<Update, UpdateCursor> paginationRequestMapper;
  private final UpdateTypeMapper updateTypeMapper;
  private final JsonPatchUtil jsonPatchUtil;

  @Inject
  InboxRequestMapper(
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper<Update, UpdateCursor> paginationRequestMapper,
      @Nonnull UpdateTypeMapper updateTypeMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.updateTypeMapper = updateTypeMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  ChangeUpdateCommand toCommand(
      @Nonnull UpdateDto existingUpdate,
      @Nonnull UserId userId,
      @Nonnull JsonMergePatch jsonMergePatch) {
    final UpdateDto desired =
        jsonPatchUtil.mergePatchDto(existingUpdate, jsonMergePatch, UpdateDto.class);

    var change =
        ChangeUpdateCommand.newBuilder()
            .updateId(UpdateId.of(existingUpdate.getId()))
            .userId(userId);

    if (!Objects.equals(desired.getId(), existingUpdate.getId())) {
      throw RestException.ofImmutableField(UpdateDto.ID_KEY);
    }
    if (!Objects.equals(desired.getCreatedAt(), existingUpdate.getCreatedAt())) {
      throw RestException.ofImmutableField(UpdateDto.CREATED_AT_KEY);
    }
    if (!Objects.equals(desired.getType(), existingUpdate.getType())) {
      throw RestException.ofImmutableField(UpdateDto.TYPE_KEY);
    }
    if (!Objects.equals(desired.getPayload(), existingUpdate.getPayload())) {
      throw RestException.ofImmutableField(UpdateDto.PAYLOAD_KEY);
    }

    if (!Objects.equals(desired.getSeen(), existingUpdate.getSeen())) {
      change.seen(desired.getSeen());
    }

    return change.build();
  }

  @Nonnull
  Query<Update, UpdateCursor> toQuery(@Nonnull ListUpdatesRequest request, @Nonnull UserId userId) {
    final var query =
        Query.newBuilder(
            paginationRequestMapper.toQuery(request.paginationRequest(), UpdateCursor.class));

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
      final SortRules<Update> sortRules =
          sortRuleMapper.toDomain(request.sortRules(), UpdateSortFieldDto.class, this::mapSortRule);
      if (sortRules != null) {
        query.sortBy(sortRules);
      }
    }

    return query.build();
  }

  private @Nonnull FieldSortRule<Update> mapSortRule(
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
