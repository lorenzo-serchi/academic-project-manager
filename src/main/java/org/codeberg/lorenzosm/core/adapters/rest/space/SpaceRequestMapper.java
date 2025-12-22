/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.space;

import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceDiscoverableStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsCreatedBefore;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceLockedStatusIs;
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
import org.codeberg.lorenzosm.common.adapters.rest.exceptions.ImmutableFieldException;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.errormappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.util.JsonPatchUtil;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.CreateSpaceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.GetSpaceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.ListSpacesRequest;
import org.codeberg.lorenzosm.core.application.dto.space.in.CreateSpaceCommand;
import org.codeberg.lorenzosm.core.application.dto.space.in.GetSpaceQuery;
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

  private final PaginationRequestMapper paginationRequestMapper;
  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;

  SpaceRequestMapper(
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  CreateSpaceCommand toCommand(@Nonnull CreateSpaceRequest request, @Nonnull UserId userId) {
    return CreateSpaceCommand.newBuilder()
        .name(SpaceName.of(request.name()))
        .description(SpaceDescription.of(request.description()))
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
   * {@code existingSpace}.
   * @throws ImmutableFieldException      if the patch changes immutable fields.
   * @throws ConstraintViolationException if the patch violates constraints defined on
   *                                      {@code SpaceDto}.
   */
  @Nonnull
  UpdateSpaceCommand toCommand(
      @Nonnull SpaceDto existingSpace, @Nonnull JsonMergePatch jsonMergePatch) {
    final SpaceDto desired =
        jsonPatchUtil.mergePatchDto(existingSpace, jsonMergePatch, SpaceDto.class);

    var update =
        UpdateSpaceCommand.newBuilder().spaceId(SpaceId.of(existingSpace.getId()));

    if (!Objects.equals(desired.getId(), existingSpace.getId())) {
      throw new ImmutableFieldException("id");
    }
    if (!Objects.equals(desired.getOrganizer(), existingSpace.getOrganizer())) {
      throw new ImmutableFieldException("organizer");
    }
    if (!Objects.equals(desired.getCreatedAt(), existingSpace.getCreatedAt())) {
      throw new ImmutableFieldException("createdAt");
    }

    if (!Objects.equals(desired.getName(), existingSpace.getName())) {
      update.name(SpaceName.of(desired.getName()));
    }
    if (!Objects.equals(desired.getDescription(), existingSpace.getDescription())) {
      update.description(SpaceDescription.of(desired.getDescription()));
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
    final SpaceId spaceId;
    try {
      spaceId = SpaceId.of(request.spaceId());
    } catch (InvalidEntityIdException e) {
      throw new SpaceNotFoundException(request.spaceId());
    }

    return new GetSpaceQuery(spaceId);
  }

  @Nullable
  Query<Space> toQuery(@Nonnull ListSpacesRequest request, @Nullable UserId userId) {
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
      if (userId != null) {
        filters.and(userIsMemberOfTheSpace(userId));
      } else {
        return null;
      }
    }
    if (request.locked() != null) {
      filters.and(spaceLockedStatusIs(request.locked()));
    }
    if (request.discoverable() != null) {
      filters.and(spaceDiscoverableStatusIs(request.discoverable()));
    }

    return Query.<Space>newBuilder()
        .filter(filters.build())
        .pagination(paginationRequestMapper.toQuery(request.paginationRequest()))
        .build();
  }
}
