/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public class TeamUpdateCommand {

  private final TeamIdExt teamId;
  private final NonNullableUpdate<Boolean> discoverable;
  private final NonNullableUpdate<Boolean> verified;

  private TeamUpdateCommand(Builder builder) {
    teamId = Objects.requireNonNull(builder.teamId);
    discoverable = builder.discoverable;
    verified = builder.verified;
  }

  public static @Nonnull Builder newBuilder(@Nonnull TeamIdExt teamId) {
    return new Builder(teamId);
  }

  public @Nonnull TeamIdExt teamId() {
    return teamId;
  }

  public @Nullable NonNullableUpdate<Boolean> discoverable() {
    return discoverable;
  }

  public @Nullable NonNullableUpdate<Boolean> verified() {
    return verified;
  }

  public static final class Builder {

    private final TeamIdExt teamId;
    private NonNullableUpdate<Boolean> discoverable;
    private NonNullableUpdate<Boolean> verified;

    private Builder(@Nonnull TeamIdExt teamId) {
      this.teamId = teamId;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = NonNullableUpdate.of(discoverable);
      return this;
    }

    public Builder verified(boolean verified) {
      this.verified = NonNullableUpdate.of(verified);
      return this;
    }

    public TeamUpdateCommand build() {
      return new TeamUpdateCommand(this);
    }
  }
}
