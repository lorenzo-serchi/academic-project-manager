/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public final class TeamJoinRequestCreationCmd extends RequestCreationCmd {

  private final TeamIdExt teamId;
  private final boolean publishingConsent;

  private <B extends Builder<B>> TeamJoinRequestCreationCmd(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamId = Objects.requireNonNull(builder.teamId);
    this.publishingConsent = builder.publishingConsent;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull TeamIdExt teamId() {
    return teamId;
  }

  public boolean publishingConsent() {
    return publishingConsent;
  }

  public static class Builder<B extends Builder<B>> extends RequestCreationCmd.Builder<B> {

    private TeamIdExt teamId;
    private boolean publishingConsent;

    public B teamId(@Nonnull TeamIdExt teamId) {
      this.teamId = teamId;
      return self();
    }

    public B publishingConsent(boolean publishingConsent) {
      this.publishingConsent = publishingConsent;
      return self();
    }

    @Override
    public @Nonnull TeamJoinRequestCreationCmd build() {
      return new TeamJoinRequestCreationCmd(this);
    }
  }
}
