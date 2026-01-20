/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public final class TeamJoinRequestEntityDto extends RequestEntityDto {

  private final TeamId teamId;
  private final Boolean publishingConsent;

  private <B extends Builder<B>> TeamJoinRequestEntityDto(@Nonnull Builder<B> builder) {
    super(builder);
    teamId = builder.teamId;
    publishingConsent = builder.publishingConsent;
  }

  public static <B extends Builder<B>> Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nullable TeamId teamId() {
    return teamId;
  }

  public @Nullable Boolean publishingConsent() {
    return publishingConsent;
  }

  public static class Builder<B extends Builder<B>> extends RequestEntityDto.Builder<B> {

    private TeamId teamId;
    private Boolean publishingConsent;

    private Builder() {}

    public B teamId(@Nullable TeamId teamId) {
      this.teamId = teamId;
      return self();
    }

    public B publishingConsent(@Nullable Boolean publishingConsent) {
      this.publishingConsent = publishingConsent;
      return self();
    }

    @Override
    public @Nonnull TeamJoinRequestEntityDto build() {
      return new TeamJoinRequestEntityDto(this);
    }
  }
}
