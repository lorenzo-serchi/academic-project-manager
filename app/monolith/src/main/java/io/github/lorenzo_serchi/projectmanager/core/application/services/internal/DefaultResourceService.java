/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static java.util.Collections.emptySet;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsAssignedToResource;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.spaceOfTheLabelIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceAssignmentIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceDbIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsAncestorOf;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsAncestorOfOrEqualTo;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsDescendantOf;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsDescendantOfOrEqualTo;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsHomeFolder;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsTrashFolder;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberHasId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationException;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Locking;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.FileDownloadQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.FileDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.ResourceMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.LabelQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.ResourceQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment.AssignmentLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label.LabelLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource.ResourceLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events.ResourceEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.ResourceCommentDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.ResourceDomainService;

@Dependent
public class DefaultResourceService extends AbstractApplicationService<Resource>
    implements ResourceService {

  private final Clock clock;
  private final AssignmentRepository assignmentRepository;
  private final LabelRepository labelRepository;
  private final LabelQueryRepository labelQueryRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final ResourceRepository resourceRepository;
  private final ResourceQueryRepository resourceQueryRepository;
  private final ResourceDomainService resourceDomainService;
  private final ResourceCommentDomainService resourceCommentDomainService;
  private final ResourceEventPublisher eventPublisher;
  private final ResourceMapper resourceMapper;

  @Inject
  DefaultResourceService(
      @Nonnull Clock clock,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull LabelRepository labelRepository,
      @Nonnull LabelQueryRepository labelQueryRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull ResourceRepository resourceRepository,
      @Nonnull ResourceQueryRepository resourceQueryRepository,
      @Nonnull ResourceDomainService resourceDomainService,
      @Nonnull ResourceCommentDomainService resourceCommentDomainService,
      @Nonnull ResourceEventPublisher eventPublisher,
      @Nonnull ResourceMapper resourceMapper) {
    super(resourceRepository);
    this.clock = clock;
    this.assignmentRepository = assignmentRepository;
    this.labelRepository = labelRepository;
    this.labelQueryRepository = labelQueryRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.resourceRepository = resourceRepository;
    this.resourceQueryRepository = resourceQueryRepository;
    this.resourceDomainService = resourceDomainService;
    this.resourceCommentDomainService = resourceCommentDomainService;
    this.eventPublisher = eventPublisher;
    this.resourceMapper = resourceMapper;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull ResourceDto createResource(
      @Nonnull ResourceCreationCommand creationCmd, @Nonnull ResourceFetchOptions fetchOptions) {
    final Assignment assignment =
        assignmentRepository
            .loadById(
                creationCmd.assignmentId(),
                Loading.with(AssignmentLoadableField.TASK)
                    .andWith(AssignmentLoadableField.SPACE)
                    .build())
            .orElseThrow(() -> AssignmentException.ofNotFound(creationCmd.assignmentId()));
    final ResourceIdExt parentFolderId = creationCmd.parentFolderId();
    final Resource parentFolder =
        parentFolderId != null
            ? resourceRepository
                .loadById(
                    parentFolderId,
                    Loading.with(ResourceLoadableField.CREATOR_USER)
                        .andWith(ResourceLoadableField.SPACE)
                        .lockingWith(LockType.OPTIMISTIC)
                        .build())
                .orElseThrow(() -> ResourceException.ofNotFound(parentFolderId))
            : resourceRepository
                .loadBy(
                    resourceIsHomeFolder().and(resourceAssignmentIs(assignment)),
                    Loading.with(ResourceLoadableField.CREATOR_USER)
                        .andWith(ResourceLoadableField.SPACE)
                        .lockingWith(LockType.OPTIMISTIC)
                        .build())
                .orElseThrow(
                    () ->
                        ApplicationException.ofDataCorruption(
                            "Could not find home folder for assignment with id '"
                                + assignment.getAssignmentId()
                                + "'"));
    final SpaceMember creator =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(creationCmd.creatorId())
                    .and(spaceOfTheSpaceMemberHasId(assignment.getSpace().getSpaceId())))
            .orElseThrow(() -> SpaceMemberException.ofNotFoundForUser(creationCmd.creatorId()));

    final Set<Label> labels =
        labelRepository.loadAll(
            labelIdIsIn(creationCmd.labelIds()).and(spaceOfTheLabelIs(assignment.getSpace())),
            Loading.with(LabelLoadableField.SPACE).build());

    final Resource resource =
        resourceDomainService.createResource(
            assignment,
            parentFolder,
            creationCmd.name(),
            creationCmd.data(),
            creator,
            labels,
            clock.instant());

    eventPublisher.publish(resource.extractDomainEvents());

    return constructDto(resource, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull ResourceDto updateResource(
      @Nonnull ResourceUpdateCommand updateCmd, @Nonnull ResourceFetchOptions fetchOptions) {
    final Resource resource =
        loadResource(
            updateCmd.resourceId(),
            fetchOptions,
            Loading.with(
                    updateCmd.parentFolderId() != null || updateCmd.name() != null
                        ? Set.of(ResourceLoadableField.PARENT_FOLDER)
                        : emptySet())
                .lockingWith(
                    updateCmd.parentFolderId() != null || updateCmd.name() != null
                        ? LockType.OPTIMISTIC
                        : LockType.NONE)
                .build());
    final Instant now = clock.instant();

    if (updateCmd.parentFolderId() != null || updateCmd.name() != null) {
      // FIXME [performance] descendants are loaded to update the materialized path, depth, and
      //  Resource-specific fields that should be consistent (e.g., deletedAt, archivedAt, status,
      //  ...), however this could be done with an atomic UPDATE instead.
      //  With the current approach, there is more likely-hood of contention.
      final Set<Resource> resourceDescendants =
          resourceRepository.loadAll(
              resourceIsDescendantOf(resourceIs(resource)), Locking.with(LockType.OPTIMISTIC));
      if (updateCmd.parentFolderId() != null) {
        // FIXME [performance] [concurrency] only the ancestors of the target folder up to
        //  (including) the LCA (Lowest Common Ancestor) between resource & target folder need to
        //  be loaded/locked in order to prevent cycles.
        //  With the current approach, the whole tree is effectively locked during a move operation.
        // load the target folder with its ancestors (to prevent cycles)
        final ResourceIdExt targetFolderId = updateCmd.parentFolderId().get();
        final Set<Resource> targetFolderWithAncestors =
            resourceRepository.loadAll(
                resourceIsAncestorOfOrEqualTo(resourceIdIs(targetFolderId)),
                Locking.with(LockType.OPTIMISTIC_FORCE_INCREMENT));
        final Resource targetFolder =
            targetFolderWithAncestors.stream()
                .filter(r -> r.getResourceId().equals(targetFolderId))
                .findFirst()
                .orElseThrow(() -> ResourceException.ofNotFound(targetFolderId));
        final Set<Resource> targetFolderAncestors =
            targetFolderWithAncestors.stream()
                .filter(r -> !r.getResourceId().equals(targetFolderId))
                .collect(Collectors.toSet());
        resourceDomainService.moveResource(
            resource,
            resourceDescendants,
            targetFolder,
            targetFolderAncestors,
            updateCmd.name() != null ? updateCmd.name().get() : null,
            updateCmd.actorUserId(),
            now);
      } else {
        resourceDomainService.changeResourceName(
            resource, resourceDescendants, updateCmd.name().get(), updateCmd.actorUserId(), now);
      }
    }

    eventPublisher.publish(resource.extractDomainEvents());

    return constructDto(resource, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void addLabelToResource(@Nonnull ResourceLabelAssignmentCommand labelAssignmentCmd) {
    final Resource resource =
        resourceRepository
            .loadById(labelAssignmentCmd.resourceId())
            .orElseThrow(() -> ResourceException.ofNotFound(labelAssignmentCmd.resourceId()));
    final Label label =
        labelRepository
            .loadById(labelAssignmentCmd.labelId())
            .orElseThrow(() -> LabelException.ofNotFound(labelAssignmentCmd.labelId()));
    resourceDomainService.addLabelToResource(resource, label, clock.instant());
    eventPublisher.publish(resource.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void removeLabelFromResource(@Nonnull ResourceLabelAssignmentCommand labelRemovalCmd) {
    final Resource resource =
        resourceRepository
            .loadById(labelRemovalCmd.resourceId())
            .orElseThrow(() -> ResourceException.ofNotFound(labelRemovalCmd.resourceId()));
    final Label label =
        labelRepository
            .loadById(labelRemovalCmd.labelId())
            .orElseThrow(() -> LabelException.ofNotFound(labelRemovalCmd.labelId()));
    resourceDomainService.removeLabelFromResource(resource, label, clock.instant());
    eventPublisher.publish(resource.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public void tombstoneResource(@Nonnull ResourceIdExt resourceId, @Nonnull UserIdExt actorUserId) {
    final Set<Resource> resourceWithDescendants =
        resourceRepository.loadAll(
            resourceIsDescendantOfOrEqualTo(resourceIdIs(resourceId)),
            Locking.with(LockType.OPTIMISTIC));
    final Resource resource =
        resourceWithDescendants.stream()
            .filter(r -> r.getResourceId().equals(resourceId))
            .findFirst()
            .orElseThrow(() -> ResourceException.ofNotFound(resourceId));
    final Set<Resource> resourceDescendants =
        resourceWithDescendants.stream()
            .filter(r -> !r.getResourceId().equals(resourceId))
            .collect(Collectors.toSet());

    // FIXME [performance] [concurrency] this locks the trash folder for an entire assignment
    final Resource trash =
        resourceRepository
            .loadBy(
                // FIXME [performance] lazy load of the resource's assignment (only needed for
                //  this filter). Add a Resource Specification to filter resource by assignment
                //  in those identified by another resource spec.
                resourceIsTrashFolder().and(resourceAssignmentIs(resource.getAssignment())),
                Locking.with(LockType.OPTIMISTIC))
            .orElseThrow(
                () ->
                    ApplicationException.ofDataCorruption(
                        "Could not find trash folder for assignment with id '"
                            + resource.getAssignment().getAssignmentId()
                            + "'"));

    resourceDomainService.moveResourceToTrash(
        resource, resourceDescendants, trash, actorUserId, clock.instant());
    eventPublisher.publish(resource.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull ResourceDto getResource(@Nonnull ResourceFetchQuery query) {
    final Resource resource = loadResource(query.resourceId(), query.fetchOptions());
    return constructDto(resource, query.fetchOptions());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull FileDto downloadFile(@Nonnull FileDownloadQuery query) {
    return resourceQueryRepository
        .downloadById(query.resourceId())
        .orElseThrow(() -> ResourceException.ofNotFound(query.resourceId()));
  }

  /**
   * Implementation note: avoid overriding this method, as {@link #getResource(ResourceFetchQuery)}
   * depends on it.
   */
  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<ResourceDto> listResources(@Nonnull ResourceListQuery query) {
    final CursoredPage<ResourceEntityDto> resources = resourceQueryRepository.findAll(query);
    return resourceMapper.toAppPageDto(resources, query.fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull ResourceCapabilities<DomainCapability> getCapabilities(
      @Nonnull ResourceIdExt resourceId, @Nullable UserIdExt userId) {
    final Resource resource =
        resourceRepository
            .loadById(resourceId, Loading.with(ResourceLoadableField.ASSIGNMENT_SPACE).build())
            .orElseThrow(() -> ResourceException.ofNotFound(resourceId));
    return doGetCapabilities(resource, userId);
  }

  /**
   * Loads the resource alongside its {@code creator} (and its {@code user}),{@code assignment},
   * {@code parent} (and its {@code task}), and {@code space} based on {@code fetchOptions}.
   *
   * @see #constructDto(Resource, ResourceFetchOptions)
   */
  private @Nonnull Resource loadResource(
      @Nonnull ResourceIdExt resourceId, @Nonnull ResourceFetchOptions fetchOptions) {
    return loadResource(resourceId, fetchOptions, EntityLoadStrategy.ofDefault());
  }

  /**
   * Loads the resource alongside its {@code creator} (and its {@code user}),{@code assignment},
   * {@code parent} (and its {@code task}), and {@code space} based on {@code fetchOptions}.
   *
   * @see #constructDto(Resource, ResourceFetchOptions)
   */
  private @Nonnull Resource loadResource(
      @Nonnull ResourceIdExt resourceId,
      @Nonnull ResourceFetchOptions fetchOptions,
      @Nonnull EntityLoadStrategy<ResourceLoadableField> loadStrategy) {
    final var compositeLoadStrategy = EntityLoadStrategy.copyOf(loadStrategy);
    for (ResourceFetchOptionalField fieldToInclude : fetchOptions.fieldsToInclude()) {
      switch (fieldToInclude) {
        case CREATOR -> compositeLoadStrategy.andWith(ResourceLoadableField.CREATOR_USER);
        case ASSIGNMENT_ID, ASSIGNMENT_SCORE ->
            compositeLoadStrategy.andWith(ResourceLoadableField.ASSIGNMENT);
        case TASK_TITLE -> compositeLoadStrategy.andWith(ResourceLoadableField.ASSIGNMENT_TASK);
        case PARENT_ID -> compositeLoadStrategy.andWith(ResourceLoadableField.PARENT_FOLDER);
        case CAPABILITIES -> compositeLoadStrategy.andWith(ResourceLoadableField.ASSIGNMENT_SPACE);
      }
    }
    return resourceRepository
        .loadById(resourceId, compositeLoadStrategy.build())
        .orElseThrow(() -> ResourceException.ofNotFound(resourceId));
  }

  /**
   * Constructs a {@code LabelDto} from the provided {@code label} and {@code fetchOptions}.
   *
   * <p><strong>Performance notes</strong>: the {@code resource} is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code creator} (and {@code user}) - if {@link ResourceFetchOptionalField#CREATOR
   *       CREATOR} is required in {@code fetchOptions}.
   *   <li>{@code assignment} if - {@link ResourceFetchOptionalField#ASSIGNMENT_ID ASSIGNMENT_ID} or
   *       {@link ResourceFetchOptionalField#ASSIGNMENT_SCORE ASSIGNMENT_SCORE} are required in
   *       {@code fetchOptions}.
   *   <li>{@code assignment} (and {@code task}) - if {@link ResourceFetchOptionalField#TASK_TITLE
   *       TASK_TITLE} is required in {@code fetchOptions}.
   *   <li>{@code parentFolder} if - {@link ResourceFetchOptionalField#PARENT_ID PARENT_ID} is
   *       required in {@code fetchOptions}.
   *   <li>{@code space} and {@code assignment} - if {@link ResourceFetchOptionalField#CAPABILITIES
   *       CAPABILITIES} is required in {@code fetchOptions}.
   * </ul>
   *
   * @see #loadResource(ResourceIdExt, ResourceFetchOptions)
   */
  private @Nonnull ResourceDto constructDto(
      @Nonnull Resource resource, @Nonnull ResourceFetchOptions fetchOptions) {
    // optionally fetch labels
    final CursoredPage<LabelEntityDto> resourceLabels =
        fetchOptions.fieldsToInclude().contains(ResourceFetchOptionalField.LABELS)
            ? labelQueryRepository.findAll(
                LabelListQuery.newBuilder(clock.instant())
                    .filterBy(labelIsAssignedToResource(resource))
                    .sortBy(fetchOptions.labelsSortRules())
                    .limit(fetchOptions.labelsLimit())
                    .build())
            : null;

    // optionally fetch ancestors
    final CursoredPage<ResourceEntityDto> resourceAncestors =
        fetchOptions.fieldsToInclude().contains(ResourceFetchOptionalField.ANCESTORS)
                || fetchOptions
                    .fieldsToInclude()
                    .contains(ResourceFetchOptionalField.ANCESTOR_CHILDREN)
            ? resourceQueryRepository.findAll(
                ResourceListQuery.newBuilder(clock.instant())
                    .filterBy(resourceIsAncestorOf(resource))
                    .limit(fetchOptions.ancestorsLimit())
                    .build())
            : null;

    // optionally fetch children...
    final Set<Long> parentFolderDbIds = new HashSet<>();
    if (fetchOptions.fieldsToInclude().contains(ResourceFetchOptionalField.CHILDREN)) {
      parentFolderDbIds.add(resource.getIdNonNull());
    }
    // ... and ancestor children
    if (fetchOptions.fieldsToInclude().contains(ResourceFetchOptionalField.ANCESTOR_CHILDREN)
        && resourceAncestors != null) {
      parentFolderDbIds.addAll(resourceAncestors.stream().map(ResourceEntityDto::id).toList());
      // root resources
      parentFolderDbIds.add(null);
    }
    final Map<Long, CursoredPage<ResourceEntityDto>> childrenMap =
        !parentFolderDbIds.isEmpty()
            ? resourceQueryRepository.findAllChildrenGroupedByParent(
                resourceDbIdIsIn(parentFolderDbIds),
                fetchOptions.childrenSortRules(),
                fetchOptions.childrenLimit())
            : null;

    // optionally calculate capabilities
    final ResourceCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(ResourceFetchOptionalField.CAPABILITIES)
            ? doGetCapabilities(resource, fetchOptions.requesterUserId())
            : null;

    return resourceMapper.toAppDto(
        resource,
        resourceLabels,
        resourceAncestors,
        childrenMap,
        domainCapabilities,
        fetchOptions.fieldsToInclude());
  }

  /**
   * <strong>Performance note</strong>: the {@code resource} is expected to be loaded with its
   * {@code assignment} (and its {@code space}).
   */
  private @Nonnull ResourceCapabilities<DomainCapability> doGetCapabilities(
      @Nonnull Resource resource, @Nullable UserIdExt userId) {
    final SpaceMember userAsSpaceMember =
        userId != null
            ? spaceMemberRepository
                .loadBy(
                    spaceMemberUserIdIs(userId).and(spaceOfTheSpaceMemberIs(resource.getSpace())),
                    Loading.with(SpaceMemberLoadableField.USER).build())
                .orElse(null)
            : null;
    return new ResourceCapabilities<>(
        resourceCommentDomainService.canCreateComment(resource, userAsSpaceMember),
        resourceDomainService.canCreateResource(
            resource.getAssignment(), resource, userAsSpaceMember),
        resourceDomainService.canMoveResource(resource),
        resourceDomainService.canArchiveResource(resource),
        resourceDomainService.canMoveResourceToTrash(resource),
        resourceDomainService.canChangeResourceName(resource),
        resourceDomainService.canAddLabelsToResource(resource),
        resourceDomainService.canRemoveLabelsFromResource(resource));
  }
}
