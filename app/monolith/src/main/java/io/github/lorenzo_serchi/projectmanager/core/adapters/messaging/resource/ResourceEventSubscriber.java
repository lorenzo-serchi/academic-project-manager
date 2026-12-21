/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource;

public class ResourceEventSubscriber {

  // TODO [messaging] align this old commented code

  //  private final AssignmentRepository assignmentRepository;
  //  private final ResourceRepository resourceRepository;
  //  private final ResourceActionRepository resourceActionRepository;
  //  private final ResourceEventMapper resourceEventMapper;
  //
  //  @Inject
  //  ResourceEventSubscriber(
  //      @Nonnull AssignmentRepository assignmentRepository,
  //      @Nonnull ResourceRepository resourceRepository,
  //      @Nonnull ResourceActionRepository resourceActionRepository,
  //      @Nonnull ResourceEventMapper resourceEventMapper) {
  //    this.assignmentRepository = assignmentRepository;
  //    this.resourceRepository = resourceRepository;
  //    this.resourceActionRepository = resourceActionRepository;
  //    this.resourceEventMapper = resourceEventMapper;
  //  }
  //
  //  @Produces
  //  @ApplicationScoped
  //  DomainEventHandlers eventHandlers() {
  //    return DomainEventHandlers.newBuilder()
  //        .forAggregateType(RESOURCE)
  //        .onEvent(ResourceArchivedDto.class, this::logArchiveAction)
  //        .onEvent(ResourceCreatedDto.class, this::setAssignmentLastActiveAt)
  //        .onEvent(ResourceCreatedDto.class, this::logCreateAction)
  //        .onEvent(ResourceRenamedDto.class, this::logRenameAction)
  //        .onEvent(ResourceMovedDto.class, this::logMoveAction)
  //        .onEvent(ResourceDeletedDto.class, this::logDeleteAction)
  //        .build();
  //  }
  //
  //  private void setAssignmentLastActiveAt(@Nonnull ResourceCreatedDto eventDto) {
  //    final ResourceCreated resourceCreated = resourceEventMapper.toDomain(eventDto);
  //    // FIXME [performance] directly load the assignment itself
  //    final Assignment assignment =
  //        resourceRepository
  //            .loadById(
  //                resourceCreated.aggregateId(),
  //                LoadStrategy.LOAD_WITH_ASSIGNMENT,
  //                Tombstoned.EXCLUDE,
  //                LockType.NONE)
  //            .orElseThrow(() -> ResourceException.ofNotFound(resourceCreated.aggregateId()))
  //            .getAssignment();
  //    assignment.setLastActiveAt(resourceCreated.timestamp());
  //  }
  //
  //  private void logArchiveAction(@Nonnull ResourceArchivedDto eventDto) {
  //    final ResourceArchived resourceArchived = resourceEventMapper.toDomain(eventDto);
  //
  //    final ResourceId resourceId = resourceArchived.aggregateId();
  //    final Resource resource =
  //        resourceRepository
  //            .loadById(resourceId, NoLoadStrategy.instance(), Tombstoned.INCLUDE, LockType.NONE)
  //            .orElseThrow(() -> ResourceException.ofNotFound(resourceId));
  //
  //    final ResourceAction createAction =
  //        ResourceFactory.initializeResourceAction(
  //            resource,
  //            resourceArchived.oldParentId(),
  //            resourceArchived.oldName(),
  //            resourceArchived.trashId(),
  //            resourceArchived.nameInTrash(),
  //            resourceArchived.actorUserId(),
  //            resourceArchived.timestamp());
  //    resourceActionRepository.add(createAction);
  //  }
  //
  //  private void logCreateAction(@Nonnull ResourceCreatedDto eventDto) {
  //    final ResourceCreated resourceCreated = resourceEventMapper.toDomain(eventDto);
  //
  //    final ResourceId resourceId = resourceCreated.aggregateId();
  //    final Resource resource =
  //        resourceRepository
  //            .loadById(resourceId, NoLoadStrategy.instance(), Tombstoned.INCLUDE, LockType.NONE)
  //            .orElseThrow(() -> ResourceException.ofNotFound(resourceId));
  //
  //    final ResourceAction createAction =
  //        ResourceFactory.initializeCreationAction(
  //            resource,
  //            resourceCreated.parentId(),
  //            resourceCreated.name(),
  //            resourceCreated.actorUserId(),
  //            resourceCreated.timestamp());
  //    resourceActionRepository.add(createAction);
  //  }
  //
  //  private void logRenameAction(@Nonnull ResourceRenamedDto eventDto) {
  //    final ResourceRenamed resourceRenamed = resourceEventMapper.toDomain(eventDto);
  //
  //    final ResourceId resourceId = resourceRenamed.aggregateId();
  //    final Resource resource =
  //        resourceRepository
  //            .loadById(resourceId, NoLoadStrategy.instance(), Tombstoned.INCLUDE, LockType.NONE)
  //            .orElseThrow(() -> ResourceException.ofNotFound(resourceId));
  //
  //    final ResourceAction renameAction =
  //        ResourceFactory.initializeRenameAction(
  //            resource,
  //            resourceRenamed.parentId(),
  //            resourceRenamed.oldName(),
  //            resourceRenamed.newName(),
  //            resourceRenamed.actorUserId(),
  //            resourceRenamed.timestamp());
  //    resourceActionRepository.add(renameAction);
  //  }
  //
  //  private void logMoveAction(@Nonnull ResourceMovedDto eventDto) {
  //    final ResourceMoved resourceMoved = resourceEventMapper.toDomain(eventDto);
  //
  //    final ResourceId resourceId = resourceMoved.aggregateId();
  //    final Resource resource =
  //        resourceRepository
  //            .loadById(resourceId, NoLoadStrategy.instance(), Tombstoned.INCLUDE, LockType.NONE)
  //            .orElseThrow(() -> ResourceException.ofNotFound(resourceId));
  //
  //    final ResourceAction moveAction =
  //        ResourceFactory.initializeMoveAction(
  //            resource,
  //            resourceMoved.oldParentId(),
  //            resourceMoved.oldName(),
  //            resourceMoved.newParentId(),
  //            resourceMoved.newName(),
  //            resourceMoved.actorUserId(),
  //            resourceMoved.timestamp());
  //    resourceActionRepository.add(moveAction);
  //  }
  //
  //  private void logDeleteAction(@Nonnull ResourceDeletedDto eventDto) {
  //    final ResourceDeleted resourceDeleted = resourceEventMapper.toDomain(eventDto);
  //
  //    final ResourceId resourceId = resourceDeleted.aggregateId();
  //    final Resource resource =
  //        resourceRepository
  //            .loadById(resourceId, NoLoadStrategy.instance(), Tombstoned.INCLUDE, LockType.NONE)
  //            .orElseThrow(() -> ResourceException.ofNotFound(resourceId));
  //
  //    final ResourceAction deleteAction =
  //        ResourceFactory.initializeDeleteAction(
  //            resource,
  //            resourceDeleted.oldParentId(),
  //            resourceDeleted.oldName(),
  //            resourceDeleted.trashId(),
  //            resourceDeleted.nameInTrash(),
  //            resourceDeleted.actorUserId(),
  //            resourceDeleted.timestamp());
  //    resourceActionRepository.add(deleteAction);
  //  }
}
