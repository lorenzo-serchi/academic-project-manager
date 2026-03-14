/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.resource.internal;

import static java.util.Collections.emptySet;
import static org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto.emptyPage;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.resource.in.CreateResourceCommand;
import org.codeberg.lorenzosm.core.application.dto.resource.in.DownloadFileQuery;
import org.codeberg.lorenzosm.core.application.dto.resource.in.GetResourceQuery;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceCursor;
import org.codeberg.lorenzosm.core.application.dto.resource.out.FileDto;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceDto;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.ResourceMapper;
import org.codeberg.lorenzosm.core.application.services.resource.ResourceService;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceRepository;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.services.ResourceDomainService;

/** Implementation note: this is a Fragile Base Class. */
@Dependent
public class DefaultResourceService extends AbstractApplicationService<Resource>
    implements ResourceService {

  private final AssignmentRepository assignmentRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final ResourceRepository resourceRepository;
  private final ResourceQueryRepository resourceQueryRepository;
  private final ResourceDomainService resourceDomainService;
  private final ResourceMapper resourceMapper;

  @Inject
  DefaultResourceService(
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull ResourceRepository resourceRepository,
      @Nonnull ResourceQueryRepository resourceQueryRepository,
      @Nonnull ResourceDomainService resourceDomainService,
      @Nonnull ResourceMapper resourceMapper) {
    super(resourceQueryRepository);
    this.assignmentRepository = assignmentRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.resourceRepository = resourceRepository;
    this.resourceQueryRepository = resourceQueryRepository;
    this.resourceDomainService = resourceDomainService;
    this.resourceMapper = resourceMapper;
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull ResourceDto createResource(@Nonnull CreateResourceCommand createCommand) {
    final Assignment assignment =
        assignmentRepository
            .findById(createCommand.assignmentId(), Assignment.LoadStrategy.LOAD_WITH_TASK)
            .orElseThrow(() -> new AssignmentNotFoundException(createCommand.assignmentId()));

    Resource parentFolder = null;
    final ResourceId parentFolderId = createCommand.parentFolderId();
    if (parentFolderId != null) {
      parentFolder =
          resourceRepository
              .findById(parentFolderId, LoadStrategy.LOAD_WITH_CHILDREN_RESOURCES_AND_CREATOR)
              .orElseThrow(() -> new ResourceNotFoundException(parentFolderId));
    }

    final SpaceMember creator =
        spaceMemberRepository
            .findByUserIdInSpace(
                createCommand.creatorId(), assignment.getSpaceId(), NoLoadStrategy.instance())
            .orElseThrow(SpaceMemberNotFoundException::new);

    final Resource resource =
        resourceDomainService.createResource(
            assignment, parentFolder, createCommand.name(), createCommand.data(), creator);

    resourceRepository.add(resource);

    // TODO: publish events

    // map parent folder
    ResourceSummaryDto parentFolderSummaryDto = null;
    if (parentFolder != null) {
      parentFolderSummaryDto =
          resourceMapper.toSummaryAppDto(
              parentFolder,
              assignment,
              assignment.getTask(),
              parentFolder.getLabels(),
              parentFolder.getCreator(),
              parentFolder.getCreator().getUser());
    }

    // no labels can be set at creation
    final Set<Label> labels = emptySet();

    // no children resources can be set at creation
    final CursoredPageDto<ResourceSummaryDto> childrenResources = emptyPage();

    // build the final DTO
    return resourceMapper.toAppDto(
        resource,
        resource.getAssignment(),
        resource.getAssignment().getTask(),
        labels,
        resource.getCreator(),
        resource.getCreator().getUser(),
        parentFolderSummaryDto,
        childrenResources);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull ResourceDto getResource(@Nonnull GetResourceQuery query) {
    final Resource resource =
        resourceRepository
            .findById(query.resourceId(), LoadStrategy.LOAD_WITH_PARENT_AND_ASSIGNMENT_AND_CREATOR)
            .orElseThrow(() -> new ResourceNotFoundException(query.resourceId()));
    final Assignment assignment = resource.getAssignment();

    // map parent folder
    ResourceSummaryDto parentFolderSummaryDto = null;
    final Resource parentFolder = resource.getParentFolder();
    if (parentFolder != null) {
      parentFolderSummaryDto =
          resourceMapper.toSummaryAppDto(
              parentFolder,
              assignment,
              assignment.getTask(),
              parentFolder.getLabels(),
              parentFolder.getCreator(),
              parentFolder.getCreator().getUser());
    }

    // fetch children resources
    final CursoredPageDto<ResourceSummaryDto> childrenResources =
        listResources(query.childrenResourcesQuery());

    // fetch labels
    final Set<Label> labels = resource.getLabels();

    // build the final DTO
    return resourceMapper.toAppDto(
        resource,
        resource.getAssignment(),
        resource.getAssignment().getTask(),
        labels,
        resource.getCreator(),
        resource.getCreator().getUser(),
        parentFolderSummaryDto,
        childrenResources);
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull FileDto downloadFile(@Nonnull DownloadFileQuery query) {
    return resourceQueryRepository
        .downloadById(query.resourceId())
        .orElseThrow(() -> new ResourceNotFoundException(query.resourceId()));
  }

  /**
   * Implementation note: avoid overriding this method, as {@link #getResource(GetResourceQuery)}
   * depends on it.
   */
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<ResourceSummaryDto> listResources(
      @Nonnull Query<Resource, ResourceCursor> query) {
    final CursoredPage<ResourceEntityDto> resources = resourceQueryRepository.findAll(query);
    return resourceMapper.toListableAppDtos(resources);
  }
}
