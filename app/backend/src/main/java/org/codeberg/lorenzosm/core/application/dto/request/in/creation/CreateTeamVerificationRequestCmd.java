/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in.creation;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public final class CreateTeamVerificationRequestCmd extends CreateRequestCmd {

  private final TeamId teamId;

  private <B extends Builder<B>> CreateTeamVerificationRequestCmd(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamId = Objects.requireNonNull(builder.teamId);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull TeamId teamId() {
    return teamId;
  }

  public static class Builder<B extends Builder<B>> extends CreateRequestCmd.Builder<B> {

    private TeamId teamId;

    public B teamId(@Nonnull TeamId teamId) {
      this.teamId = teamId;
      return self();
    }

    @Override
    public @Nonnull CreateTeamVerificationRequestCmd build() {
      return new CreateTeamVerificationRequestCmd(this);
    }
  }
}
