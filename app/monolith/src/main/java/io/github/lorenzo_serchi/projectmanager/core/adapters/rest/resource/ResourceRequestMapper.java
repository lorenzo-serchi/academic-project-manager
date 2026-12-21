/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceAssignmentIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceAssignmentScoreIsGreaterThanOrEqualTo;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceAssignmentScoreIsLessThan;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceFullPathIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceHasLabelInHierarchyOfLabelWithIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsCreatedBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceMatchesTextSearchQuery;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceMediaTypeIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceNameContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceNameIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceParentFolderHasId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourcePathIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourcePublishedStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceRootStateIs;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.io.FilenameUtils;
import org.apache.tika.Tika;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions.RestException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.LabelRequestMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.command.ResourceCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.command.ResourceCreationRequest.ResourceMetadataDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.FileDownloadRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceListOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceSortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceSortRuleDto.ResourceSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceCreationParameters;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.FileDownloadQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceSortRule.ResourceSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceData;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourcePath;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.jboss.resteasy.reactive.multipart.FileUpload;

@Dependent
public class ResourceRequestMapper {

  private static final Tika tika = new Tika();
  private final LabelRequestMapper labelRequestMapper;
  private final IdMapper idMapper;
  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final JsonPatchUtil jsonPatchUtil;

  @Inject
  ResourceRequestMapper(
      @Nonnull LabelRequestMapper labelRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.labelRequestMapper = labelRequestMapper;
    this.idMapper = idMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  ResourceCreationCommand toCreationCommand(
      @Nonnull ResourceCreationRequest request, @Nonnull UserIdExt userId) {
    return ResourceCreationCommand.newBuilder()
        .assignmentId(
            idMapper.toDomainThrowingOnInvalid(
                request.assignmentId(), AssignmentIdExt::of, AssignmentException::ofNotFound))
        .resourceParameters(
            toResourceCreationParameters(
                request.metadata().parentFolderId(),
                request.metadata().resourceName(),
                request.data()))
        .creatorId(userId)
        .labelIds(idMapper.toDomainSkippingInvalid(request.metadata().labelIds(), LabelIdExt::of))
        .build();
  }

  @Nonnull
  ResourceUpdateCommand toUpdateCommand(
      @Nonnull ResourceDto currentResource,
      @Nonnull JsonNode patch,
      @Nonnull UserIdExt actorUserId) {
    final var update =
        ResourceUpdateCommand.newBuilder(ResourceIdExt.of(currentResource.id()))
            .actorUserId(actorUserId);

    jsonPatchUtil
        .applyMergePatch(ResourceDto.class, currentResource, patch)
        .forEachChangedField(
            (fieldName, patchedResource) -> {
              switch (fieldName) {
                case ResourceDto.PARENT_FOLDER_ID_KEY -> {
                  // ensure there was no attempt to set it to null
                  if (patch.get(fieldName).isNull()) {
                    throw RestException.ofFieldCannotBeSetToNull(fieldName);
                  }
                  final ResourceIdExt patchedParentFolderId =
                      // since the (optional) field changed, it could never be null...
                      Objects.requireNonNull(patchedResource.parentFolderId())
                          .map(
                              idString ->
                                  idMapper.toDomainThrowingOnInvalid(
                                      idString, ResourceIdExt::of, ResourceException::ofNotFound))
                          // ... nor could its value
                          .getNonNull();
                  update.parentFolderId(patchedParentFolderId);
                }
                case ResourceDto.NAME_KEY -> update.name(ResourceName.of(patchedResource.name()));
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  ResourceLabelAssignmentCommand toLabelAssignmentCommand(
      @Nonnull String resourceIdString, @Nonnull String labelIdString) {
    final ResourceIdExt resourceId =
        idMapper.toDomainThrowingOnInvalid(
            resourceIdString, ResourceIdExt::of, ResourceException::ofNotFound);
    final LabelIdExt labelId =
        idMapper.toDomainThrowingOnInvalid(
            labelIdString, LabelIdExt::of, LabelException::ofNotFound);
    return new ResourceLabelAssignmentCommand(resourceId, labelId);
  }

  @Nonnull
  FileDownloadQuery toDownloadQuery(@Nonnull FileDownloadRequest request) {
    final ResourceIdExt fileId =
        idMapper.toDomainThrowingOnInvalid(
            request.fileId(), ResourceIdExt::of, ResourceException::ofNotFound);
    return new FileDownloadQuery(fileId);
  }

  @Nonnull
  ResourceFetchQuery toFetchQuery(@Nonnull String requestId) {
    return doToFetchQuery(ResourceFetchRequest.ofDefault(requestId), null);
  }

  @Nonnull
  ResourceFetchQuery toFetchQuery(
      @Nonnull ResourceFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  ResourceFetchOptions toFetchOptions(
      @Nonnull ResourceFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  ResourceListQuery toListQuery(@Nonnull ResourceListRequest request) {
    final var query =
        ResourceListQuery.newBuilder(
                paginationRequestMapper.toDomain(request.paginationOptions(), ResourceCursor.class))
            .labelsLimit(request.listOptions().labelsLimit())
            .labelsSortRules(
                labelRequestMapper.mapSortRules(request.listOptions().labelsSortRules()))
            .ancestorsLimit(request.listOptions().ancestorsLimit())
            .ancestorsSortRules(
                List.of(new ResourceSortRule(ResourceSortField.DEPTH, SortDirection.DESC)))
            .childrenLimit(request.listOptions().childrenLimit())
            .childrenSortRules(mapSortRules(request.sortRules()));

    // map search query
    if (request.textSearchQuery() != null) {
      query
          .textSearchQuery(request.textSearchQuery())
          .andFilterBy(resourceMatchesTextSearchQuery(request.textSearchQuery()))
          .sortBy(new TextSearchRelevanceSortRule(request.textSearchQuery(), SortDirection.DESC));
    }

    // map filters
    final Builder<Resource> filters = Specification.newBuilder();

    if (!request.resourceIds().isEmpty()) {
      final Set<ResourceIdExt> resourceIds =
          idMapper.toDomainSkippingInvalid(request.resourceIds(), ResourceIdExt::of);
      filters.and(resourceIdIsIn(resourceIds));
    }
    if (!request.assignmentIds().isEmpty()) {
      final Set<AssignmentIdExt> assignmentIds =
          idMapper.toDomainSkippingInvalid(request.assignmentIds(), AssignmentIdExt::of);
      filters.and(resourceAssignmentIdIsIn(assignmentIds));
    }
    if (request.mediaType() != null) {
      filters.and(resourceMediaTypeIs(request.mediaType().toString()));
    }
    if (request.nameContains() != null) {
      filters.and(resourceNameContains(request.nameContains()));
    }
    if (request.name() != null) {
      // FIXME [api] exceptions thrown here should be mapped to empty page
      filters.and(resourceNameIs(ResourceName.of(request.name())));
    }
    if (request.path() != null) {
      // FIXME [api] exceptions thrown here should be mapped to empty page
      final ResourcePath path = ResourcePath.of(normalizePath(request.path()));
      filters.and(resourcePathIs(path));
    }
    if (request.fullPath() != null) {
      // FIXME [api] exceptions thrown here should be mapped to empty page
      final ResourcePath fullPath = ResourcePath.of(normalizePath(request.fullPath()));
      filters.and(resourceFullPathIs(fullPath));
    }
    if (request.parentFolderId() != null) {
      final ResourceIdExt parentFolderId =
          idMapper.toDomainOrNull(request.parentFolderId(), ResourceIdExt::of);
      if (parentFolderId != null) {
        filters.and(resourceParentFolderHasId(parentFolderId));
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
      final UserIdExt creatorUserId =
          idMapper.toDomainOrNull(request.creatorUserId(), UserIdExt::of);
      if (creatorUserId != null) {
        filters.and(resourceIsCreatedBy(creatorUserId));
      }
    }
    if (request.scoreGreaterThanOrEqual() != null) {
      filters.and(resourceAssignmentScoreIsGreaterThanOrEqualTo(request.scoreGreaterThanOrEqual()));
    }
    if (request.scoreLessThan() != null) {
      filters.and(resourceAssignmentScoreIsLessThan(request.scoreLessThan()));
    }
    if (!request.labelIds().isEmpty()) {
      final Set<LabelIdExt> labelIds =
          idMapper.toDomainSkippingInvalid(request.labelIds(), LabelIdExt::of);
      filters.and(resourceHasLabelInHierarchyOfLabelWithIdIn(labelIds));
    }
    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(mapSortRules(request.sortRules()));
    }

    // map optional fields
    query.fieldsToInclude(
        request.listOptions().fieldsToInclude().stream()
            .map(this::mapListOptionalField)
            .collect(Collectors.toSet()));

    return query.build();
  }

  private @Nonnull ResourceCreationParameters toResourceCreationParameters(
      @Nullable String parentFolderIdString,
      @Nullable String nameString,
      @Nullable FileUpload fileUpload) {
    final ResourceIdExt parentFolderId =
        parentFolderIdString != null
            ? idMapper.toDomainThrowingOnInvalid(
                parentFolderIdString, ResourceIdExt::of, ResourceException::ofNotFound)
            : null;
    final ResourceName name;
    if (nameString != null) {
      name = ResourceName.of(FilenameUtils.removeExtension(nameString));
    } else if (fileUpload != null) {
      name = ResourceName.of(FilenameUtils.removeExtension(fileUpload.fileName()));
    } else {
      throw RestException.ofMandatoryField(ResourceMetadataDto.RESOURCE_NAME_KEY);
    }

    // FIXME [performance] use object storage instead
    final ResourceData data;
    if (fileUpload != null) {
      try {
        final byte[] bytes = Files.readAllBytes(fileUpload.uploadedFile());
        final String mediaType = tika.detect(bytes);
        data = ResourceData.of(bytes, mediaType);
      } catch (IOException e) {
        throw new BadRequestException();
      }
    } else {
      data = null;
    }

    return new ResourceCreationParameters(parentFolderId, name, data);
  }

  private @Nonnull String normalizePath(@Nonnull String rawPath) {
    final String lowercasePath = rawPath.toLowerCase().trim();
    final StringBuilder normalizedPath = new StringBuilder();
    if (!lowercasePath.startsWith("/")) {
      normalizedPath.append("/");
    }
    normalizedPath.append(lowercasePath);
    return normalizedPath.toString();
  }

  private @Nonnull List<ResourceSortRule> mapSortRules(
      @Nonnull List<ResourceSortRuleDto> sortRuleDtos) {
    return sortRuleMapper.toDomain(sortRuleDtos, this::mapSortRule);
  }

  private @Nonnull ResourceSortRule mapSortRule(
      @Nonnull ResourceSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final ResourceSortField resourceSortField =
        switch (sortFieldDto) {
          case DEPTH -> ResourceSortField.DEPTH;
          case NAME -> ResourceSortField.NAME;
          case SIZE -> ResourceSortField.SIZE;
          case CREATED_AT -> ResourceSortField.CREATED_AT;
        };
    return new ResourceSortRule(resourceSortField, sortDirection);
  }

  private @Nonnull ResourceFetchQuery doToFetchQuery(
      @Nonnull ResourceFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final ResourceIdExt resourceId =
        idMapper.toDomainThrowingOnInvalid(
            request.resourceId(), ResourceIdExt::of, ResourceException::ofNotFound);
    return new ResourceFetchQuery(
        resourceId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull ResourceFetchOptions doToFetchOptions(
      @Nonnull ResourceFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return ResourceFetchOptions.newBuilder()
        .labelsSortRules(labelRequestMapper.mapSortRules(fetchOptionsDto.labelsSortRules()))
        .labelsLimit(fetchOptionsDto.labelsLimit())
        .childrenSortRules(
            fetchOptionsDto.childrenSortRules().stream()
                .map(csr -> sortRuleMapper.toDomain(csr, this::mapSortRule))
                .toList())
        .childrenLimit(fetchOptionsDto.childrenLimit())
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .ancestorsLimit(fetchOptionsDto.ancestorsLimit())
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull ResourceListOptionalField mapListOptionalField(
      @Nonnull ResourceListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CREATOR -> ResourceListOptionalField.CREATOR;
      case ASSIGNMENT_ID -> ResourceListOptionalField.ASSIGNMENT_ID;
      case ASSIGNMENT_SCORE -> ResourceListOptionalField.ASSIGNMENT_SCORE;
      case TASK_TITLE -> ResourceListOptionalField.TASK_TITLE;
      case LABELS -> ResourceListOptionalField.LABELS;
      case CHILDREN -> ResourceListOptionalField.CHILDREN;
      case PARENT_ID -> ResourceListOptionalField.PARENT_ID;
      case ANCESTORS -> ResourceListOptionalField.ANCESTORS;
      case ANCESTOR_CHILDREN -> ResourceListOptionalField.ANCESTOR_CHILDREN;
    };
  }

  private @Nonnull ResourceFetchOptionalField mapFetchOptionalField(
      @Nonnull ResourceFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CREATOR -> ResourceFetchOptionalField.CREATOR;
      case ASSIGNMENT_ID -> ResourceFetchOptionalField.ASSIGNMENT_ID;
      case ASSIGNMENT_SCORE -> ResourceFetchOptionalField.ASSIGNMENT_SCORE;
      case TASK_TITLE -> ResourceFetchOptionalField.TASK_TITLE;
      case LABELS -> ResourceFetchOptionalField.LABELS;
      case CHILDREN -> ResourceFetchOptionalField.CHILDREN;
      case PARENT_ID -> ResourceFetchOptionalField.PARENT_ID;
      case ANCESTORS -> ResourceFetchOptionalField.ANCESTORS;
      case ANCESTOR_CHILDREN -> ResourceFetchOptionalField.ANCESTOR_CHILDREN;
      case CAPABILITIES -> ResourceFetchOptionalField.CAPABILITIES;
    };
  }
}
