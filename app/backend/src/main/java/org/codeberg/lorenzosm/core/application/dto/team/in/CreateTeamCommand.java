/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.team.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public class CreateTeamCommand {

  private final SpaceId spaceId;
  private final boolean discoverable;
  private final boolean creatorPublishingConsent;
  private final UserId creatorId;

  private CreateTeamCommand(Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    discoverable = builder.discoverable;
    creatorPublishingConsent = builder.creatorPublishingConsent;
    creatorId = Objects.requireNonNull(builder.creatorId);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }

  public boolean discoverable() {
    return discoverable;
  }

  public boolean creatorPublishingConsent() {
    return creatorPublishingConsent;
  }

  public @Nonnull UserId creatorId() {
    return creatorId;
  }

  public static final class Builder {

    private SpaceId spaceId;
    private Boolean discoverable;
    private Boolean creatorPublishingConsent;
    private UserId creatorId;

    private Builder() {
    }

    public Builder spaceId(@Nonnull SpaceId spaceId) {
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

    public Builder creatorId(@Nonnull UserId creatorId) {
      this.creatorId = creatorId;
      return this;
    }

    public CreateTeamCommand build() {
      return new CreateTeamCommand(this);
    }
  }
}
