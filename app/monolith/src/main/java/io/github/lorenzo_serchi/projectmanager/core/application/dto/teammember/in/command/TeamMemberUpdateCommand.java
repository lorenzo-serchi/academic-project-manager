/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;

public class TeamMemberUpdateCommand {
  private final TeamMemberIdExt teamMemberId;
  private final NonNullableUpdate<Boolean> publishingConsent;

  private TeamMemberUpdateCommand(@Nonnull Builder builder) {
    teamMemberId = Objects.requireNonNull(builder.teamMemberId);
    publishingConsent = builder.publishingConsent;
  }

  public static Builder newBuilder(@Nonnull TeamMemberIdExt teamMemberId) {
    return new Builder(teamMemberId);
  }

  public @Nonnull TeamMemberIdExt teamMemberId() {
    return teamMemberId;
  }

  public @Nullable NonNullableUpdate<Boolean> publishingConsent() {
    return publishingConsent;
  }

  public static final class Builder {

    private final TeamMemberIdExt teamMemberId;
    private NonNullableUpdate<Boolean> publishingConsent;

    private Builder(@Nonnull TeamMemberIdExt teamMemberId) {
      this.teamMemberId = teamMemberId;
    }

    public Builder publishingConsent(boolean publishingConsent) {
      this.publishingConsent = NonNullableUpdate.of(publishingConsent);
      return this;
    }

    public TeamMemberUpdateCommand build() {
      return new TeamMemberUpdateCommand(this);
    }
  }
}
