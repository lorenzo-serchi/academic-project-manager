/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.space.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public class CreateSpaceCommand {

  private final SpaceName name;
  private final SpaceDescription spaceDescription;
  private final boolean locked;
  private final boolean discoverable;
  private final String candidatePassword;
  private final String advisorPassword;
  private final UserId creatorId;

  private CreateSpaceCommand(@Nonnull Builder builder) {
    name = Objects.requireNonNull(builder.name);
    spaceDescription = Objects.requireNonNull(builder.spaceDescription);
    locked = builder.locked;
    discoverable = builder.discoverable;
    candidatePassword = Objects.requireNonNull(builder.candidatePassword);
    advisorPassword = Objects.requireNonNull(builder.advisorPassword);
    creatorId = Objects.requireNonNull(builder.creatorId);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceName name() {
    return name;
  }

  public @Nonnull SpaceDescription description() {
    return spaceDescription;
  }

  public boolean locked() {
    return locked;
  }

  public boolean discoverable() {
    return discoverable;
  }

  public @Nonnull String candidatePassword() {
    return candidatePassword;
  }

  public @Nonnull String advisorPassword() {
    return advisorPassword;
  }

  public @Nonnull UserId creatorId() {
    return creatorId;
  }

  public static final class Builder {

    private SpaceName name;
    private SpaceDescription spaceDescription;
    private boolean locked;
    private boolean discoverable;
    private String candidatePassword;
    private String advisorPassword;
    private UserId creatorId;

    private Builder() {
    }

    public Builder name(@Nonnull SpaceName name) {
      this.name = name;
      return this;
    }

    public Builder description(@Nonnull SpaceDescription spaceDescription) {
      this.spaceDescription = spaceDescription;
      return this;
    }

    public Builder locked(boolean locked) {
      this.locked = locked;
      return this;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public Builder candidatePassword(@Nonnull String candidatePassword) {
      this.candidatePassword = candidatePassword;
      return this;
    }

    public Builder advisorPassword(@Nonnull String advisorPassword) {
      this.advisorPassword = advisorPassword;
      return this;
    }

    public Builder creatorId(@Nonnull UserId creatorId) {
      this.creatorId = creatorId;
      return this;
    }

    public CreateSpaceCommand build() {
      return new CreateSpaceCommand(this);
    }
  }
}
