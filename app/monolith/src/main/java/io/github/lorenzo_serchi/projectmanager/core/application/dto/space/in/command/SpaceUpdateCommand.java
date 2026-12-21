/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;

public class SpaceUpdateCommand {

  private final SpaceIdExt spaceId;
  private final NonNullableUpdate<SpaceName> name;
  private final NonNullableUpdate<SpaceDescription> description;
  private final NonNullableUpdate<Boolean> locked;
  private final NonNullableUpdate<Boolean> discoverable;
  private final NonNullableUpdate<Boolean> allowTaskProposals;
  private final NonNullableUpdate<Byte> teamMembershipsLimit;

  private SpaceUpdateCommand(@Nonnull Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    name = builder.name;
    description = builder.description;
    locked = builder.locked;
    discoverable = builder.discoverable;
    allowTaskProposals = builder.allowTaskProposals;
    teamMembershipsLimit = builder.teamMembershipsLimit;
  }

  public static @Nonnull Builder newBuilder(@Nonnull SpaceIdExt spaceId) {
    return new Builder(spaceId);
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nullable NonNullableUpdate<SpaceName> name() {
    return name;
  }

  public @Nullable NonNullableUpdate<SpaceDescription> description() {
    return description;
  }

  public @Nullable NonNullableUpdate<Boolean> locked() {
    return locked;
  }

  public @Nullable NonNullableUpdate<Boolean> discoverable() {
    return discoverable;
  }

  public @Nullable NonNullableUpdate<Boolean> allowTaskProposals() {
    return allowTaskProposals;
  }

  public @Nullable NonNullableUpdate<Byte> teamMembershipsLimit() {
    return teamMembershipsLimit;
  }

  public static class Builder {

    private final SpaceIdExt spaceId;
    private NonNullableUpdate<SpaceName> name;
    private NonNullableUpdate<SpaceDescription> description;
    private NonNullableUpdate<Boolean> locked;
    private NonNullableUpdate<Boolean> discoverable;
    private NonNullableUpdate<Boolean> allowTaskProposals;
    private NonNullableUpdate<Byte> teamMembershipsLimit;

    private Builder(@Nonnull SpaceIdExt spaceId) {
      this.spaceId = spaceId;
    }

    public Builder name(@Nonnull SpaceName name) {
      this.name = NonNullableUpdate.of(name);
      return this;
    }

    public Builder description(@Nonnull SpaceDescription spaceDescription) {
      this.description = NonNullableUpdate.of(spaceDescription);
      return this;
    }

    public Builder locked(boolean locked) {
      this.locked = NonNullableUpdate.of(locked);
      return this;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = NonNullableUpdate.of(discoverable);
      return this;
    }

    public Builder allowTaskProposals(boolean allowTaskProposals) {
      this.allowTaskProposals = NonNullableUpdate.of(allowTaskProposals);
      return this;
    }

    public Builder teamMembershipsLimit(byte teamMembershipsLimit) {
      this.teamMembershipsLimit = NonNullableUpdate.of(teamMembershipsLimit);
      return this;
    }

    public SpaceUpdateCommand build() {
      return new SpaceUpdateCommand(this);
    }
  }
}
