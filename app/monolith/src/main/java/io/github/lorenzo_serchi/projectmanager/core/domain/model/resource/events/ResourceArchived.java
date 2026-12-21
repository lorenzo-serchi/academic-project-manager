/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class ResourceArchived extends ResourceEvent {

  private final ResourceIdExt oldParentId;
  private final ResourceName oldName;
  private final ResourceIdExt trashId;
  private final ResourceName nameInTrash;
  private final UserIdExt actorUserId;

  public ResourceArchived(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull ResourceIdExt aggregateId,
      @Nonnull ResourceIdExt trashId,
      @Nonnull ResourceName nameInTrash,
      @Nullable ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nonnull UserIdExt actorUserId) {
    super(id, timestamp, aggregateId);
    this.oldParentId = Objects.requireNonNull(oldParentId);
    this.oldName = Objects.requireNonNull(oldName);
    this.trashId = Objects.requireNonNull(trashId);
    this.nameInTrash = Objects.requireNonNull(nameInTrash);
    this.actorUserId = Objects.requireNonNull(actorUserId);
  }

  public @Nonnull ResourceIdExt oldParentId() {
    return oldParentId;
  }

  public @Nonnull ResourceName oldName() {
    return oldName;
  }

  public @Nonnull ResourceIdExt trashId() {
    return trashId;
  }

  public @Nonnull ResourceName nameInTrash() {
    return nameInTrash;
  }

  public @Nonnull UserIdExt actorUserId() {
    return actorUserId;
  }
}
