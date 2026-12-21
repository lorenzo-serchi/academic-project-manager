/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public final class TeamJoinRequestEntityDto extends RequestEntityDto {

  private final TeamIdExt teamId;
  private final boolean publishingConsent;

  private <B extends Builder<B>> TeamJoinRequestEntityDto(@Nonnull Builder<B> builder) {
    super(builder);
    teamId = Objects.requireNonNull(builder.teamId);
    publishingConsent = builder.publishingConsent;
  }

  public static <B extends Builder<B>> Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull TeamIdExt teamId() {
    return teamId;
  }

  public @Nonnull Boolean publishingConsent() {
    return publishingConsent;
  }

  public static class Builder<B extends Builder<B>> extends RequestEntityDto.Builder<B> {

    private TeamIdExt teamId;
    private boolean publishingConsent;

    private Builder() {}

    public B teamId(@Nonnull TeamIdExt teamId) {
      this.teamId = teamId;
      return self();
    }

    public B publishingConsent(boolean publishingConsent) {
      this.publishingConsent = publishingConsent;
      return self();
    }

    @Override
    public @Nonnull TeamJoinRequestEntityDto build() {
      return new TeamJoinRequestEntityDto(this);
    }
  }
}
