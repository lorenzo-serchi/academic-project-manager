/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.space;

import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceDiscoverableStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsCreatedBefore;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceLockedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceMatchesTextSearchQuery;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceNameContains;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceOrganizerHasUserIdIn;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.userIsMemberOfTheSpace;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.validation.ConstraintViolationException;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.exceptions.RestException;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.rest.util.HtmlSanitizer;
import org.codeberg.lorenzosm.common.adapters.rest.util.JsonPatchUtil;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.CreateSpaceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.GetSpaceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.ListSpacesRequest;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.SpaceSortRuleDto.SpaceSortFieldDto;
import org.codeberg.lorenzosm.core.application.dto.space.in.CreateSpaceCommand;
import org.codeberg.lorenzosm.core.application.dto.space.in.GetSpaceQuery;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceCursor;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSortRule;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSortRule.SpaceSortField;
import org.codeberg.lorenzosm.core.application.dto.space.in.UpdateSpaceCommand;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceDto;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
class SpaceRequestMapper {

  private final PaginationRequestMapper<Space, SpaceCursor> paginationRequestMapper;
  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;
  private final SortRuleMapper sortRuleMapper;
  private final HtmlSanitizer htmlSanitizer;

  SpaceRequestMapper(
      @Nonnull PaginationRequestMapper<Space, SpaceCursor> paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull HtmlSanitizer htmlSanitizer) {
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
    this.sortRuleMapper = sortRuleMapper;
    this.htmlSanitizer = htmlSanitizer;
  }

  @Nonnull
  CreateSpaceCommand toCommand(@Nonnull CreateSpaceRequest request, @Nonnull UserId userId) {
    final String sanitizedDescription = htmlSanitizer.sanitize(request.description());

    return CreateSpaceCommand.newBuilder()
        .name(SpaceName.of(request.name()))
        .description(SpaceDescription.of(sanitizedDescription))
        .locked(request.locked())
        .discoverable(request.discoverable())
        .candidatePassword(request.candidatePassword())
        .advisorPassword(request.advisorPassword())
        .creatorId(userId)
        .build();
  }

  /**
   * Applies the given {@code jsonMergePatch} to {@code existingSpace} and produces an equivalent
   * {@code UpdateSpaceCommand}.
   *
   * @return an update command that is equivalent to applying the {@code jsonMergePath} to the
   *     {@code existingSpace}.
   * @throws RestException if the patch changes immutable fields.
   * @throws ConstraintViolationException if the patch violates constraints defined on {@code
   *     SpaceDto}.
   */
  @Nonnull
  UpdateSpaceCommand toCommand(
      @Nonnull SpaceDto existingSpace, @Nonnull JsonMergePatch jsonMergePatch) {
    final SpaceDto desired =
        jsonPatchUtil.mergePatchDto(existingSpace, jsonMergePatch, SpaceDto.class);

    var update = UpdateSpaceCommand.newBuilder().spaceId(SpaceId.of(existingSpace.getId()));

    if (!Objects.equals(desired.getId(), existingSpace.getId())) {
      throw RestException.ofImmutableField(SpaceDto.ID_KEY);
    }
    if (!Objects.equals(desired.getOrganizer(), existingSpace.getOrganizer())) {
      throw RestException.ofImmutableField(SpaceDto.ORGANIZER_KEY);
    }
    if (!Objects.equals(desired.getCreatedAt(), existingSpace.getCreatedAt())) {
      throw RestException.ofImmutableField(SpaceDto.CREATED_AT_KEY);
    }

    if (!Objects.equals(desired.getName(), existingSpace.getName())) {
      update.name(SpaceName.of(desired.getName()));
    }
    if (!Objects.equals(desired.getDescription(), existingSpace.getDescription())) {
      final String sanitizedDescription = htmlSanitizer.sanitize(desired.getDescription());
      update.description(SpaceDescription.of(sanitizedDescription));
    }
    if (!Objects.equals(desired.getLocked(), existingSpace.getLocked())) {
      update.locked(desired.getLocked());
    }
    if (!Objects.equals(desired.getDiscoverable(), existingSpace.getDiscoverable())) {
      update.discoverable(desired.getDiscoverable());
    }

    return update.build();
  }

  @Nonnull
  GetSpaceQuery toQuery(@Nonnull GetSpaceRequest request) {
    final SpaceId spaceId =
        idMapper.toDomainThrowingOnInvalid(
            request.spaceId(), SpaceId::of, SpaceNotFoundException::new);

    return new GetSpaceQuery(spaceId);
  }

  @Nullable
  Query<Space, SpaceCursor> toQuery(@Nonnull ListSpacesRequest request, @Nullable UserId userId) {
    final var query =
        Query.newBuilder(
            paginationRequestMapper.toQuery(request.paginationRequest(), SpaceCursor.class));

    // map search query
    if (request.textSearchQuery() != null) {
      query
          .textSearchQuery(request.textSearchQuery())
          .filter(spaceMatchesTextSearchQuery(request.textSearchQuery()))
          .sortBy(new TextSearchRelevanceSortRule<>(request.textSearchQuery(), SortDirection.DESC));
    }

    // map filters
    final SpecificationBuilder<Space> filters = SpecificationBuilder.newBuilder();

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
      final Set<UserId> ids =
          idMapper.toDomainSkippingInvalid(request.organizerUserIdIn(), UserId::of);
      filters.and(spaceOrganizerHasUserIdIn(ids));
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
        return null;
      }
    }
    if (request.locked() != null) {
      filters.and(spaceLockedStatusIs(request.locked()));
    }
    if (request.discoverable() != null) {
      filters.and(spaceDiscoverableStatusIs(request.discoverable()));
    }

    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRules<Space> sortRules =
          sortRuleMapper.toDomain(request.sortRules(), SpaceSortFieldDto.class, this::mapSortRule);
      if (sortRules != null) {
        query.sortBy(sortRules);
      }
    }

    return query.build();
  }

  private @Nonnull FieldSortRule<Space> mapSortRule(
      @Nonnull SpaceSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final SpaceSortField spaceSortField =
        switch (sortFieldDto) {
          case NAME -> SpaceSortField.NAME;
          case CREATED_AT -> SpaceSortField.CREATED_AT;
          case MEMBERS_COUNT -> SpaceSortField.MEMBERS_COUNT;
        };
    return new SpaceSortRule(spaceSortField, sortDirection);
  }
}
