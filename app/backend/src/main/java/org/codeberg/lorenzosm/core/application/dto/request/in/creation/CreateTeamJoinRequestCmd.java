/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in.creation;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public final class CreateTeamJoinRequestCmd extends CreateRequestCmd {

  private final TeamId teamId;
  private final boolean publishingConsent;

  private <B extends Builder<B>> CreateTeamJoinRequestCmd(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamId = Objects.requireNonNull(builder.teamId);
    this.publishingConsent = builder.publishingConsent;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull TeamId teamId() {
    return teamId;
  }

  public boolean publishingConsent() {
    return publishingConsent;
  }

  public static class Builder<B extends Builder<B>> extends CreateRequestCmd.Builder<B> {

    private TeamId teamId;
    private boolean publishingConsent;

    public B teamId(@Nonnull TeamId teamId) {
      this.teamId = teamId;
      return self();
    }

    public B publishingConsent(boolean publishingConsent) {
      this.publishingConsent = publishingConsent;
      return self();
    }

    @Override
    public @Nonnull CreateTeamJoinRequestCmd build() {
      return new CreateTeamJoinRequestCmd(this);
    }
  }
}
