/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public final class TeamVerificationRequestEntityDto extends RequestEntityDto {

  private final TeamIdExt teamId;

  private <B extends Builder<B>> TeamVerificationRequestEntityDto(@Nonnull Builder<B> builder) {
    super(builder);
    teamId = Objects.requireNonNull(builder.teamId);
  }

  public static <B extends Builder<B>> Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull TeamIdExt teamId() {
    return teamId;
  }

  public static class Builder<B extends Builder<B>> extends RequestEntityDto.Builder<B> {

    private TeamIdExt teamId;

    private Builder() {}

    public B teamId(@Nonnull TeamIdExt teamId) {
      this.teamId = teamId;
      return self();
    }

    @Override
    public @Nonnull TeamVerificationRequestEntityDto build() {
      return new TeamVerificationRequestEntityDto(this);
    }
  }
}
