/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource;

import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceAssignmentScoreIsGreaterThanOrEqualTo;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceAssignmentScoreIsLessThan;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceBelongsToAssignmentWithIdIn;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceHasLabelIn;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceIsCreatedBefore;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceIsCreatedBy;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceMediaTypeIs;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceNameContains;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceParentFolderIs;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourcePathIs;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourcePublishedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.resourceRootStateIs;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Set;
import org.apache.tika.Tika;
import org.codeberg.lorenzosm.common.adapters.rest.exceptions.RestException;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.CreateResourceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.CreateResourceRequest.ResourceMetadataDto;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.DownloadFileRequest;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.GetResourceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.ListResourcesRequest;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.ResourceSortRuleDto.ResourceSortFieldDto;
import org.codeberg.lorenzosm.core.application.dto.resource.in.CreateResourceCommand;
import org.codeberg.lorenzosm.core.application.dto.resource.in.DownloadFileQuery;
import org.codeberg.lorenzosm.core.application.dto.resource.in.GetResourceQuery;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceCursor;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSortRule;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSortRule.ResourceSortField;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourcePath;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.jboss.resteasy.reactive.multipart.FileUpload;

@Dependent
class ResourceRequestMapper {

  private static final Tika tika = new Tika();
  private final IdMapper idMapper;
  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper<Resource, ResourceCursor> paginationRequestMapper;

  @Inject
  ResourceRequestMapper(
      @Nonnull IdMapper idMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper<Resource, ResourceCursor> paginationRequestMapper) {
    this.idMapper = idMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
  }

  @Nonnull
  CreateResourceCommand toCommand(@Nonnull CreateResourceRequest request, @Nonnull UserId userId) {
    final var createCommand = CreateResourceCommand.newBuilder();

    // map the assignment identifier
    final AssignmentId assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            request.metadata().assignmentId(), AssignmentId::of, AssignmentNotFoundException::new);
    createCommand.assignmentId(assignmentId);

    // map the parent folder identifier, if any
    if (request.metadata().parentFolderId() != null) {
      final ResourceId parentFolderId =
          idMapper.toDomainThrowingOnInvalid(
              request.metadata().parentFolderId(), ResourceId::of, ResourceNotFoundException::new);
      createCommand.parentFolderId(parentFolderId);
    }

    if (request.data() == null) {
      final String resourceName = request.metadata().resourceName();
      if (resourceName == null) {
        throw RestException.ofMandatoryField(ResourceMetadataDto.RESOURCE_NAME_KEY);
      }
      createCommand.name(ResourceName.of(resourceName));
    } else {
      final FileUpload fileUpload = request.data();

      // set the name
      if (request.metadata().resourceName() != null) {
        createCommand.name(ResourceName.of(request.metadata().resourceName()));
      } else {
        createCommand.name(ResourceName.of(fileUpload.fileName()));
      }

      // FIXME: [performance] stream to DB instead.
      // read the data
      final ResourceData resourceData;
      try {
        final byte[] bytes = Files.readAllBytes(fileUpload.uploadedFile());
        final String mediaType = tika.detect(bytes);
        resourceData = ResourceData.of(bytes, mediaType);
      } catch (IOException e) {
        throw new BadRequestException();
      }
      createCommand.data(resourceData);
    }

    return createCommand.creatorId(userId).build();
  }

  @Nonnull
  DownloadFileQuery toQuery(@Nonnull DownloadFileRequest request) {
    final ResourceId fileId =
        idMapper.toDomainThrowingOnInvalid(
            request.fileId(), ResourceId::of, ResourceNotFoundException::new);
    return new DownloadFileQuery(fileId);
  }

  @Nonnull
  GetResourceQuery toQuery(@Nonnull GetResourceRequest request) {
    final ResourceId resourceId =
        idMapper.toDomainThrowingOnInvalid(
            request.resourceId(), ResourceId::of, ResourceNotFoundException::new);
    final var query =
        Query.newBuilder(
                Pagination.newBuilder(new ResourceCursor()).build())
            .filter(resourceParentFolderIs(resourceId));
    if (!request.sortRules().isEmpty()) {
      final SortRules<Resource> sortRules =
          sortRuleMapper.toDomain(
              request.sortRules(), ResourceSortFieldDto.class, this::mapSortRule);
      if (sortRules != null) {
        query.sortBy(sortRules);
      }
    }

    return new GetResourceQuery(resourceId, query.build());
  }

  @Nonnull
  Query<Resource, ResourceCursor> toQuery(@Nonnull ListResourcesRequest request) {
    final var query =
        Query.newBuilder(
            paginationRequestMapper.toQuery(request.paginationRequest(), ResourceCursor.class));

    // map filters
    final SpecificationBuilder<Resource> filters = SpecificationBuilder.newBuilder();

    if (!request.assignmentIds().isEmpty()) {
      final Set<AssignmentId> assignmentIds =
          idMapper.toDomainSkippingInvalid(request.assignmentIds(), AssignmentId::of);
      filters.and(resourceBelongsToAssignmentWithIdIn(assignmentIds));
    }
    if (request.mediaType() != null) {
      filters.and(resourceMediaTypeIs(request.mediaType().toString()));
    }
    if (request.nameContains() != null) {
      filters.and(resourceNameContains(request.nameContains()));
    }
    if (request.path() != null) {
      final String normalizedPath = request.path().toLowerCase().trim();
      final StringBuilder resourcePath = new StringBuilder();
      if (!normalizedPath.startsWith("/")) {
        resourcePath.append("/");
      }
      resourcePath.append(normalizedPath);
      if (!normalizedPath.endsWith("/")) {
        resourcePath.append("/");
      }
      filters.and(resourcePathIs(ResourcePath.of(resourcePath.toString(), true)));
    }
    if (request.parentFolderId() != null) {
      final ResourceId parentFolderId =
          idMapper.toDomainOrNull(request.parentFolderId(), ResourceId::of);
      if (parentFolderId != null) {
        filters.and(resourceParentFolderIs(parentFolderId));
      }
    }
    if (request.rootOnly() != null) {
      filters.and(resourceRootStateIs(request.rootOnly()));
    }
    if (request.published() != null) {
      filters.and(resourcePublishedStatusIs(request.published()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(resourceIsCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (request.createdBefore() != null) {
      filters.and(resourceIsCreatedBefore(request.createdBefore()));
    }
    if (request.creatorUserId() != null) {
      final UserId creatorUserId = idMapper.toDomainOrNull(request.creatorUserId(), UserId::of);
      if (creatorUserId != null) {
        filters.and(resourceIsCreatedBy(creatorUserId));
      }
    }
    if (!request.labelIds().isEmpty()) {
      final Set<LabelId> labelIds =
          idMapper.toDomainSkippingInvalid(request.labelIds(), LabelId::of);
      filters.and(resourceHasLabelIn(labelIds));
    }
    if (request.scoreGreaterThanOrEqual() != null) {
      filters.and(resourceAssignmentScoreIsGreaterThanOrEqualTo(request.scoreGreaterThanOrEqual()));
    }
    if (request.scoreLessThan() != null) {
      filters.and(resourceAssignmentScoreIsLessThan(request.scoreLessThan()));
    }
    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRules<Resource> sortRules =
          sortRuleMapper.toDomain(
              request.sortRules(), ResourceSortFieldDto.class, this::mapSortRule);
      if (sortRules != null) {
        query.sortBy(sortRules);
      }
    }

    return query.build();
  }

  private @Nonnull FieldSortRule<Resource> mapSortRule(
      @Nonnull ResourceSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final ResourceSortField resourceSortField =
        switch (sortFieldDto) {
          case NAME -> ResourceSortField.NAME;
          case SIZE -> ResourceSortField.SIZE;
          case CREATED_AT -> ResourceSortField.CREATED_AT;
        };
    return new ResourceSortRule(resourceSortField, sortDirection);
  }
}
