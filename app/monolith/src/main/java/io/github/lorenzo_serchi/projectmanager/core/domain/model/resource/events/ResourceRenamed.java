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

public final class ResourceRenamed extends ResourceEvent {

  private final ResourceIdExt parentId;
  private final ResourceName oldName;
  private final ResourceName newName;
  private final UserIdExt actorUserId;

  public ResourceRenamed(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull ResourceIdExt aggregateId,
      @Nullable ResourceIdExt parentId,
      @Nonnull ResourceName oldName,
      @Nonnull ResourceName newName,
      @Nonnull UserIdExt actorUserId) {
    super(id, timestamp, aggregateId);
    this.parentId = Objects.requireNonNull(parentId);
    this.oldName = Objects.requireNonNull(oldName);
    this.newName = Objects.requireNonNull(newName);
    this.actorUserId = Objects.requireNonNull(actorUserId);
  }

  public @Nullable ResourceIdExt parentId() {
    return parentId;
  }

  public @Nonnull ResourceName newName() {
    return newName;
  }

  public @Nonnull ResourceName oldName() {
    return oldName;
  }

  public @Nonnull UserIdExt actorUserId() {
    return actorUserId;
  }
}
