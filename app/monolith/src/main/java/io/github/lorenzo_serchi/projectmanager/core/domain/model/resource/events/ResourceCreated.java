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

public final class ResourceCreated extends ResourceEvent {

  private final ResourceIdExt parentId;
  private final ResourceName name;
  private final UserIdExt actorUserId;

  public ResourceCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull ResourceIdExt aggregateId,
      @Nullable ResourceIdExt parentId,
      @Nonnull ResourceName name,
      @Nonnull UserIdExt actorUserId) {
    super(id, timestamp, aggregateId);
    this.parentId = parentId;
    this.name = Objects.requireNonNull(name);
    this.actorUserId = Objects.requireNonNull(actorUserId);
  }

  public @Nullable ResourceIdExt parentId() {
    return parentId;
  }

  public @Nonnull ResourceName name() {
    return name;
  }

  public @Nonnull UserIdExt actorUserId() {
    return actorUserId;
  }
}
