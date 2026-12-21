/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class ResourceActionFactory extends DomainModelFactory {

  private ResourceActionFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull ResourceAction initializeResourceAction(
      @Nonnull Resource resource,
      @Nonnull ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nonnull ResourceIdExt archiveId,
      @Nonnull ResourceName nameInArchive,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return ResourceAction.ofArchive(
        ResourceActionIdExt.of(randomId()),
        resource,
        oldParentId,
        oldName,
        archiveId,
        nameInArchive,
        actorUserId,
        timestamp);
  }

  public static @Nonnull ResourceAction initializeCreationAction(
      @Nonnull Resource resource,
      @Nullable ResourceIdExt parentId,
      @Nonnull ResourceName name,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return ResourceAction.ofCreate(
        ResourceActionIdExt.of(randomId()), resource, parentId, name, actorUserId, timestamp);
  }

  public static @Nonnull ResourceAction initializeRenameAction(
      @Nonnull Resource resource,
      @Nullable ResourceIdExt parentId,
      @Nonnull ResourceName oldName,
      @Nonnull ResourceName newName,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return ResourceAction.ofRename(
        ResourceActionIdExt.of(randomId()),
        resource,
        parentId,
        oldName,
        newName,
        actorUserId,
        timestamp);
  }

  public static @Nonnull ResourceAction initializeMoveAction(
      @Nonnull Resource resource,
      @Nullable ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nullable ResourceIdExt newParentId,
      @Nonnull ResourceName newName,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return ResourceAction.ofMove(
        ResourceActionIdExt.of(randomId()),
        resource,
        oldParentId,
        oldName,
        newParentId,
        newName,
        actorUserId,
        timestamp);
  }

  public static @Nonnull ResourceAction initializeDeleteAction(
      @Nonnull Resource resource,
      @Nonnull ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nonnull ResourceIdExt trashId,
      @Nonnull ResourceName nameInTrash,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant timestamp) {
    return ResourceAction.ofDelete(
        ResourceActionIdExt.of(randomId()),
        resource,
        oldParentId,
        oldName,
        trashId,
        nameInTrash,
        actorUserId,
        timestamp);
  }
}
