/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.space.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.common.util.Update;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;

public class UpdateSpaceCommand {

  private final SpaceId spaceId;
  private final Update<SpaceName> name;
  private final Update<SpaceDescription> description;
  private final Update<Boolean> locked;
  private final Update<Boolean> discoverable;

  private UpdateSpaceCommand(Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    name = builder.name;
    description = builder.description;
    locked = builder.locked;
    discoverable = builder.discoverable;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }

  public @Nullable Update<SpaceName> name() {
    return name;
  }

  public @Nullable Update<SpaceDescription> description() {
    return description;
  }

  public @Nullable Update<Boolean> locked() {
    return locked;
  }

  public @Nullable Update<Boolean> discoverable() {
    return discoverable;
  }

  public static class Builder {

    private SpaceId spaceId;
    private Update<SpaceName> name;
    private Update<SpaceDescription> description;
    private Update<Boolean> locked;
    private Update<Boolean> discoverable;

    private Builder() {
    }

    public Builder spaceId(@Nonnull SpaceId spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder name(@Nonnull SpaceName name) {
      this.name = Update.of(name);
      return this;
    }

    public Builder description(@Nonnull SpaceDescription spaceDescription) {
      this.description = Update.of(spaceDescription);
      return this;
    }

    public Builder locked(@Nonnull Boolean locked) {
      this.locked = Update.of(locked);
      return this;
    }

    public Builder discoverable(@Nonnull Boolean discoverable) {
      this.discoverable = Update.of(discoverable);
      return this;
    }

    public UpdateSpaceCommand build() {
      return new UpdateSpaceCommand(this);
    }
  }
}
