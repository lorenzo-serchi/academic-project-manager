/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class ResourceUpdateCommand {

  private final ResourceIdExt resourceId;
  private final NonNullableUpdate<ResourceIdExt> parentFolderId;
  private final NonNullableUpdate<ResourceName> name;
  private final UserIdExt actorUserId;

  private ResourceUpdateCommand(@Nonnull Builder builder) {
    resourceId = Objects.requireNonNull(builder.resourceId);
    parentFolderId = builder.parentFolderId;
    name = builder.name;
    actorUserId = Objects.requireNonNull(builder.actorUserId);
  }

  public static @Nonnull Builder newBuilder(@Nonnull ResourceIdExt resourceId) {
    return new Builder(resourceId);
  }

  public @Nonnull ResourceIdExt resourceId() {
    return resourceId;
  }

  public @Nullable NonNullableUpdate<ResourceIdExt> parentFolderId() {
    return parentFolderId;
  }

  public @Nullable NonNullableUpdate<ResourceName> name() {
    return name;
  }

  public @Nonnull UserIdExt actorUserId() {
    return actorUserId;
  }

  public static final class Builder {

    private final ResourceIdExt resourceId;
    private NonNullableUpdate<ResourceIdExt> parentFolderId;
    private NonNullableUpdate<ResourceName> name;
    private UserIdExt actorUserId;

    private Builder(@Nonnull ResourceIdExt resourceId) {
      this.resourceId = resourceId;
    }

    public Builder parentFolderId(@Nonnull ResourceIdExt targetFolderId) {
      this.parentFolderId = NonNullableUpdate.of(targetFolderId);
      return this;
    }

    public Builder name(@Nonnull ResourceName name) {
      this.name = NonNullableUpdate.of(name);
      return this;
    }

    public Builder actorUserId(@Nonnull UserIdExt actorUserId) {
      this.actorUserId = actorUserId;
      return this;
    }

    public ResourceUpdateCommand build() {
      return new ResourceUpdateCommand(this);
    }
  }
}
