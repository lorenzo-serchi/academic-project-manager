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

public final class ResourceMoved extends ResourceEvent {

  private final ResourceIdExt oldParentId;
  private final ResourceName oldName;
  private final ResourceIdExt newParentId;
  private final ResourceName newName;
  private final UserIdExt actorUserId;

  public ResourceMoved(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull ResourceIdExt aggregateId,
      @Nullable ResourceIdExt newParentId,
      @Nonnull ResourceName newName,
      @Nullable ResourceIdExt oldParentId,
      @Nonnull ResourceName oldName,
      @Nonnull UserIdExt actorUserId) {
    super(id, timestamp, aggregateId);
    this.oldParentId = Objects.requireNonNull(oldParentId);
    this.oldName = Objects.requireNonNull(oldName);
    this.newParentId = Objects.requireNonNull(newParentId);
    this.newName = Objects.requireNonNull(newName);
    this.actorUserId = Objects.requireNonNull(actorUserId);
  }

  public @Nullable ResourceIdExt oldParentId() {
    return oldParentId;
  }

  public @Nonnull ResourceName oldName() {
    return oldName;
  }

  public @Nullable ResourceIdExt newParentId() {
    return newParentId;
  }

  public @Nonnull ResourceName newName() {
    return newName;
  }

  public @Nonnull UserIdExt actorUserId() {
    return actorUserId;
  }
}
