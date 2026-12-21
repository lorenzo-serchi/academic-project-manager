/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util.EventMapperUtils;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto.LabelAssignedToResourceDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto.LabelRemovedFromResourceDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto.ResourceArchivedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto.ResourceCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto.ResourceCreatedDto.Payload;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto.ResourceDeletedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto.ResourceEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto.ResourceMovedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resource.dto.ResourceRenamedDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events.LabelAssignedToResource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events.LabelRemovedFromResource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events.ResourceArchived;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events.ResourceCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events.ResourceDeleted;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events.ResourceEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events.ResourceMoved;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events.ResourceRenamed;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class ResourceEventMapper
    implements DomainEventMapper<ResourceIdExt, ResourceEvent, ResourceEventDto> {

  private final EventMapperUtils eventMapperUtils;

  @Inject
  public ResourceEventMapper(@Nonnull EventMapperUtils eventMapperUtils) {
    this.eventMapperUtils = eventMapperUtils;
  }

  @Override
  public @Nonnull ResourceEventDto toDto(@Nonnull ResourceEvent event) {
    return switch (event) {
      case LabelAssignedToResource labelAssignedToResource ->
          serializeEvent(labelAssignedToResource);
      case LabelRemovedFromResource labelRemovedFromResource ->
          serializeEvent(labelRemovedFromResource);
      case ResourceArchived resourceArchived -> serializeEvent(resourceArchived);
      case ResourceCreated resourceCreated -> serializeEvent(resourceCreated);
      case ResourceDeleted resourceDeleted -> serializeEvent(resourceDeleted);
      case ResourceMoved resourceMoved -> serializeEvent(resourceMoved);
      case ResourceRenamed resourceRenamed -> serializeEvent(resourceRenamed);
    };
  }

  private @Nonnull LabelAssignedToResourceDto serializeEvent(
      @Nonnull LabelAssignedToResource labelAssignedToResource) {
    return new LabelAssignedToResourceDto(
        labelAssignedToResource.id(),
        labelAssignedToResource.aggregateId().toString(),
        labelAssignedToResource.timestamp(),
        new LabelAssignedToResourceDto.Payload(labelAssignedToResource.labelId().toString()));
  }

  private @Nonnull LabelRemovedFromResourceDto serializeEvent(
      @Nonnull LabelRemovedFromResource labelRemovedFromResource) {
    return new LabelRemovedFromResourceDto(
        labelRemovedFromResource.id(),
        labelRemovedFromResource.aggregateId().toString(),
        labelRemovedFromResource.timestamp(),
        new LabelRemovedFromResourceDto.Payload(labelRemovedFromResource.labelId().toString()));
  }

  private @Nonnull ResourceArchivedDto serializeEvent(@Nonnull ResourceArchived resourceArchived) {
    return new ResourceArchivedDto(
        resourceArchived.id(),
        resourceArchived.aggregateId().toString(),
        resourceArchived.timestamp(),
        new ResourceArchivedDto.Payload(
            resourceArchived.oldParentId().toString(),
            resourceArchived.oldName().getText(),
            resourceArchived.trashId().toString(),
            resourceArchived.nameInTrash().getText(),
            resourceArchived.actorUserId().toString()));
  }

  public @Nonnull ResourceArchived toDomain(@Nonnull ResourceArchivedDto e) {
    final var p = e.payload();
    return new ResourceArchived(
        e.id(),
        e.timestamp(),
        eventMapperUtils.deserializeAggregateId(e.aggregateId(), ResourceIdExt::of, e),
        eventMapperUtils.deserializeField(
            p.trashId(), ResourceIdExt::of, ResourceArchivedDto.Payload.TRASH_ID_KEY, e),
        eventMapperUtils.deserializeField(
            p.nameInTrash(), ResourceName::of, ResourceArchivedDto.Payload.NAME_IN_TRASH_KEY, e),
        eventMapperUtils.deserializeField(
            p.oldParentId(), ResourceIdExt::of, ResourceArchivedDto.Payload.OLD_PARENT_ID_KEY, e),
        eventMapperUtils.deserializeField(
            p.oldName(), ResourceName::of, ResourceArchivedDto.Payload.OLD_NAME_KEY, e),
        deserializeActorUserId(p.actorUserId(), e));
  }

  private @Nonnull ResourceCreatedDto serializeEvent(@Nonnull ResourceCreated resourceCreated) {
    return new ResourceCreatedDto(
        resourceCreated.id(),
        resourceCreated.aggregateId().toString(),
        resourceCreated.timestamp(),
        new Payload(
            resourceCreated.parentId() != null ? resourceCreated.parentId().toString() : null,
            resourceCreated.name().getText(),
            resourceCreated.actorUserId().toString()));
  }

  public @Nonnull ResourceCreated toDomain(@Nonnull ResourceCreatedDto e) {
    final var p = e.payload();
    return new ResourceCreated(
        e.id(),
        e.timestamp(),
        eventMapperUtils.deserializeAggregateId(e.aggregateId(), ResourceIdExt::of, e),
        p.parentId() != null
            ? eventMapperUtils.deserializeField(
                p.parentId(), ResourceIdExt::of, Payload.PARENT_ID_KEY, e)
            : null,
        eventMapperUtils.deserializeField(p.name(), ResourceName::of, Payload.NAME_KEY, e),
        deserializeActorUserId(p.actorUserId(), e));
  }

  private @Nonnull ResourceDeletedDto serializeEvent(@Nonnull ResourceDeleted resourceDeleted) {
    return new ResourceDeletedDto(
        resourceDeleted.id(),
        resourceDeleted.aggregateId().toString(),
        resourceDeleted.timestamp(),
        new ResourceDeletedDto.Payload(
            resourceDeleted.oldParentId() != null ? resourceDeleted.oldParentId().toString() : null,
            resourceDeleted.oldName().getText(),
            resourceDeleted.trashId().toString(),
            resourceDeleted.nameInTrash().getText(),
            resourceDeleted.actorUserId().toString()));
  }

  public @Nonnull ResourceDeleted toDomain(@Nonnull ResourceDeletedDto e) {
    final var p = e.payload();
    return new ResourceDeleted(
        e.id(),
        e.timestamp(),
        eventMapperUtils.deserializeAggregateId(e.aggregateId(), ResourceIdExt::of, e),
        eventMapperUtils.deserializeField(
            p.trashId(), ResourceIdExt::of, ResourceDeletedDto.Payload.TRASH_ID_KEY, e),
        eventMapperUtils.deserializeField(
            p.oldName(), ResourceName::of, ResourceDeletedDto.Payload.NAME_IN_TRASH_KEY, e),
        p.oldParentId() != null
            ? eventMapperUtils.deserializeField(
                p.oldParentId(), ResourceIdExt::of, ResourceDeletedDto.Payload.OLD_PARENT_ID_KEY, e)
            : null,
        eventMapperUtils.deserializeField(
            p.oldName(), ResourceName::of, ResourceDeletedDto.Payload.OLD_NAME_KEY, e),
        deserializeActorUserId(p.actorUserId(), e));
  }

  private @Nonnull ResourceMovedDto serializeEvent(@Nonnull ResourceMoved resourceMoved) {
    return new ResourceMovedDto(
        resourceMoved.id(),
        resourceMoved.aggregateId().toString(),
        resourceMoved.timestamp(),
        new ResourceMovedDto.Payload(
            resourceMoved.oldParentId() != null ? resourceMoved.oldParentId().toString() : null,
            resourceMoved.oldName().getText(),
            resourceMoved.newParentId() != null ? resourceMoved.newParentId().toString() : null,
            resourceMoved.newName().getText(),
            resourceMoved.actorUserId().toString()));
  }

  public @Nonnull ResourceMoved toDomain(@Nonnull ResourceMovedDto e) {
    final var p = e.payload();
    return new ResourceMoved(
        e.id(),
        e.timestamp(),
        eventMapperUtils.deserializeAggregateId(e.aggregateId(), ResourceIdExt::of, e),
        p.newParentId() != null
            ? eventMapperUtils.deserializeField(
                p.newParentId(), ResourceIdExt::of, ResourceMovedDto.Payload.NEW_PARENT_ID_KEY, e)
            : null,
        eventMapperUtils.deserializeField(
            p.oldName(), ResourceName::of, ResourceMovedDto.Payload.NEW_NAME_KEY, e),
        p.oldParentId() != null
            ? eventMapperUtils.deserializeField(
                p.oldParentId(), ResourceIdExt::of, ResourceMovedDto.Payload.OLD_PARENT_ID_KEY, e)
            : null,
        eventMapperUtils.deserializeField(
            p.oldName(), ResourceName::of, ResourceMovedDto.Payload.OLD_NAME_KEY, e),
        deserializeActorUserId(p.actorUserId(), e));
  }

  private @Nonnull ResourceRenamedDto serializeEvent(@Nonnull ResourceRenamed resourceRenamed) {
    return new ResourceRenamedDto(
        resourceRenamed.id(),
        resourceRenamed.aggregateId().toString(),
        resourceRenamed.timestamp(),
        new ResourceRenamedDto.Payload(
            resourceRenamed.parentId() != null ? resourceRenamed.parentId().toString() : null,
            resourceRenamed.oldName().getText(),
            resourceRenamed.newName().getText(),
            resourceRenamed.actorUserId().toString()));
  }

  public @Nonnull ResourceRenamed toDomain(@Nonnull ResourceRenamedDto e) {
    final var p = e.payload();
    return new ResourceRenamed(
        e.id(),
        e.timestamp(),
        eventMapperUtils.deserializeAggregateId(e.aggregateId(), ResourceIdExt::of, e),
        p.parentId() != null
            ? eventMapperUtils.deserializeField(
                p.parentId(), ResourceIdExt::of, ResourceRenamedDto.Payload.PARENT_ID_KEY, e)
            : null,
        eventMapperUtils.deserializeField(
            p.oldName(), ResourceName::of, ResourceRenamedDto.Payload.OLD_NAME_KEY, e),
        eventMapperUtils.deserializeField(
            p.newName(), ResourceName::of, ResourceRenamedDto.Payload.NEW_NAME_KEY, e),
        deserializeActorUserId(p.actorUserId(), e));
  }

  private @Nonnull UserIdExt deserializeActorUserId(
      @Nonnull String actorUserId, @Nonnull ResourceEventDto eventDto) {
    return eventMapperUtils.deserializeField(
        actorUserId, UserIdExt::of, ResourceEventDto.ACTOR_USER_ID_KEY, eventDto);
  }
}
