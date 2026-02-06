/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.team.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.common.util.Update;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public class UpdateTeamCommand {

  private final TeamId teamId;
  private final Update<Boolean> discoverable;
  private final Update<Boolean> verified;

  private UpdateTeamCommand(Builder builder) {
    teamId = Objects.requireNonNull(builder.teamId);
    discoverable = builder.discoverable;
    verified = builder.verified;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull TeamId teamId() {
    return teamId;
  }

  public @Nullable Update<Boolean> discoverable() {
    return discoverable;
  }

  public @Nullable Update<Boolean> verified() {
    return verified;
  }

  public static final class Builder {

    private TeamId teamId;
    private Update<Boolean> discoverable;
    private Update<Boolean> verified;

    private Builder() {}

    public Builder teamId(@Nonnull TeamId teamId) {
      this.teamId = teamId;
      return this;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = Update.of(discoverable);
      return this;
    }

    public Builder verified(boolean verified) {
      this.verified = Update.of(verified);
      return this;
    }

    public UpdateTeamCommand build() {
      return new UpdateTeamCommand(this);
    }
  }
}
