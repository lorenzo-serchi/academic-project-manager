/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public final class TeamVerificationRequestCreationCmd extends RequestCreationCmd {

  private final TeamIdExt teamId;

  private <B extends Builder<B>> TeamVerificationRequestCreationCmd(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamId = Objects.requireNonNull(builder.teamId);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull TeamIdExt teamId() {
    return teamId;
  }

  public static class Builder<B extends Builder<B>> extends RequestCreationCmd.Builder<B> {

    private TeamIdExt teamId;

    public B teamId(@Nonnull TeamIdExt teamId) {
      this.teamId = teamId;
      return self();
    }

    @Override
    public @Nonnull TeamVerificationRequestCreationCmd build() {
      return new TeamVerificationRequestCreationCmd(this);
    }
  }
}
