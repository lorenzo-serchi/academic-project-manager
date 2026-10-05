/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.tree.DefaultTreeNodeName_;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceName_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
public class ResourceAction extends AbstractBaseEntity {

  @Embedded private @NotNull ResourceActionIdExt actionId;

  @Enumerated(EnumType.STRING)
  private @NotNull ResourceActionType type;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Resource resource;

  @Embedded
  @AttributeOverride(name = ResourceIdExt_.ID, column = @Column(name = "old_parent_id_ext"))
  private ResourceIdExt oldParentId;

  @Embedded
  @AttributeOverride(
      name = ResourceName_.NAME + "." + DefaultTreeNodeName_.NAME_TEXT,
      column = @Column(name = "old_name"))
  private ResourceName oldName;

  @Embedded
  @AttributeOverride(name = ResourceIdExt_.ID, column = @Column(name = "new_parent_id_ext"))
  private ResourceIdExt newParentId;

  @Embedded
  @AttributeOverride(
      name = ResourceName_.NAME + "." + DefaultTreeNodeName_.NAME_TEXT,
      column = @Column(name = "new_name"))
  private ResourceName newName;

  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "actor_user_id_ext"))
  private @NotNull UserIdExt actorUserId;

  private @PastOrPresent @NotNull Instant timestamp;

  protected ResourceAction() {}

  private ResourceAction(
      @Nonnull ResourceActionIdExt actionId,
      @Nonnull ResourceActionType type,
      @Nonnull Resource resource,
      @Nullable ResourceIdExt oldParentId,
      @Nullable ResourceName oldName,
      @Nullable ResourceIdExt newParentId,
      @Nullable ResourceName newName,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    this.actionId = Objects.requireNonNull(actionId);
    this.type = Objects.requireNonNull(type);
    this.resource = Objects.requireNonNull(resource);
    this.oldParentId = oldParentId;
    this.oldName = oldName;
    this.newParentId = newParentId;
    this.newName = newName;
    this.actorUserId = Objects.requireNonNull(actorUserId);
    this.timestamp = Objects.requireNonNull(timestamp);
  }

  static @Nonnull ResourceAction ofArchive(
      @Nonnull ResourceActionIdExt actionId,
      @Nonnull Resource resource,
      @Nonnull ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nonnull ResourceIdExt archiveId,
      @Nonnull ResourceName nameInArchive,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return new ResourceAction(
        actionId,
        ResourceActionType.ARCHIVE,
        resource,
        Objects.requireNonNull(oldParentId),
        Objects.requireNonNull(oldName),
        Objects.requireNonNull(archiveId),
        Objects.requireNonNull(nameInArchive),
        actorUserId,
        timestamp);
  }

  static @Nonnull ResourceAction ofCreate(
      @Nonnull ResourceActionIdExt actionId,
      @Nonnull Resource resource,
      @Nullable ResourceIdExt parentId,
      @Nonnull ResourceName name,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return new ResourceAction(
        actionId,
        ResourceActionType.CREATE,
        resource,
        null,
        null,
        parentId,
        Objects.requireNonNull(name),
        actorUserId,
        timestamp);
  }

  static @Nonnull ResourceAction ofRename(
      @Nonnull ResourceActionIdExt actionId,
      @Nonnull Resource resource,
      @Nullable ResourceIdExt parentId,
      @Nonnull ResourceName oldName,
      @Nonnull ResourceName newName,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return new ResourceAction(
        actionId,
        ResourceActionType.RENAME,
        resource,
        parentId,
        Objects.requireNonNull(oldName),
        parentId,
        Objects.requireNonNull(newName),
        actorUserId,
        timestamp);
  }

  static @Nonnull ResourceAction ofMove(
      @Nonnull ResourceActionIdExt actionId,
      @Nonnull Resource resource,
      @Nullable ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nullable ResourceIdExt newParentId,
      @Nonnull ResourceName newName,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return new ResourceAction(
        actionId,
        ResourceActionType.MOVE,
        resource,
        oldParentId,
        Objects.requireNonNull(oldName),
        newParentId,
        Objects.requireNonNull(newName),
        actorUserId,
        timestamp);
  }

  static @Nonnull ResourceAction ofDelete(
      @Nonnull ResourceActionIdExt actionId,
      @Nonnull Resource resource,
      @Nonnull ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nonnull ResourceIdExt trashId,
      @Nonnull ResourceName nameInTrash,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return new ResourceAction(
        actionId,
        ResourceActionType.DELETE,
        resource,
        Objects.requireNonNull(oldParentId),
        Objects.requireNonNull(oldName),
        Objects.requireNonNull(trashId),
        Objects.requireNonNull(nameInTrash),
        actorUserId,
        timestamp);
  }

  public @Nonnull ResourceActionIdExt getActionId() {
    return actionId;
  }

  public @Nonnull ResourceActionType getType() {
    return type;
  }

  public @Nonnull Resource getResource() {
    return resource;
  }

  public @Nullable ResourceIdExt getOldParentId() {
    return oldParentId;
  }

  public @Nullable ResourceName getOldName() {
    return oldName;
  }

  public @Nullable ResourceIdExt getNewParentId() {
    return newParentId;
  }

  public @Nullable ResourceName getNewName() {
    return newName;
  }

  public @Nonnull UserIdExt getActorUserId() {
    return actorUserId;
  }

  public @Nonnull Instant getTimestamp() {
    return timestamp;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), actionId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceAction that)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(actionId, that.actionId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", ResourceAction.class.getSimpleName() + "[", "]")
        .add("actionId=" + actionId)
        .toString();
  }

  public enum ResourceActionLoadableField implements EntityLoadableField {
    RESOURCE
  }
}
