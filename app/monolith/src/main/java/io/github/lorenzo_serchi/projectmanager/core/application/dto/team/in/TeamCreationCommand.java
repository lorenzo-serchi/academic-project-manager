/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public class TeamCreationCommand {

  private final SpaceIdExt spaceId;
  private final boolean discoverable;
  private final boolean creatorPublishingConsent;
  private final UserIdExt creatorUserId;

  private TeamCreationCommand(Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    discoverable = builder.discoverable;
    creatorPublishingConsent = builder.creatorPublishingConsent;
    creatorUserId = Objects.requireNonNull(builder.creatorUserId);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public boolean discoverable() {
    return discoverable;
  }

  public boolean creatorPublishingConsent() {
    return creatorPublishingConsent;
  }

  public @Nonnull UserIdExt creatorUserId() {
    return creatorUserId;
  }

  public static final class Builder {

    private SpaceIdExt spaceId;
    private Boolean discoverable;
    private Boolean creatorPublishingConsent;
    private UserIdExt creatorUserId;

    private Builder() {}

    public Builder spaceId(@Nonnull SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public Builder creatorPublishingConsent(boolean creatorPublishingConsent) {
      this.creatorPublishingConsent = creatorPublishingConsent;
      return this;
    }

    public Builder creatorUserId(@Nonnull UserIdExt creatorUserId) {
      this.creatorUserId = creatorUserId;
      return this;
    }

    public TeamCreationCommand build() {
      return new TeamCreationCommand(this);
    }
  }
}
