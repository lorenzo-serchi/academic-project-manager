/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public final class TeamVerificationRequestEntityDto extends RequestEntityDto {

  private final TeamId teamId;

  private <B extends Builder<B>> TeamVerificationRequestEntityDto(@Nonnull Builder<B> builder) {
    super(builder);
    teamId = builder.teamId;
  }

  public static <B extends Builder<B>> Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nullable TeamId teamId() {
    return teamId;
  }

  public static class Builder<B extends Builder<B>> extends RequestEntityDto.Builder<B> {

    private TeamId teamId;

    private Builder() {}

    public B teamId(@Nonnull TeamId teamId) {
      this.teamId = teamId;
      return self();
    }

    @Override
    public @Nonnull TeamVerificationRequestEntityDto build() {
      return new TeamVerificationRequestEntityDto(this);
    }
  }
}
