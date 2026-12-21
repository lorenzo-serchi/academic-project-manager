/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;

public final class SpaceMemberUpdateCommand {
  private final SpaceMemberIdExt spaceMemberId;
  private final NullableUpdate<Instant> leftAt;
  private final NonNullableUpdate<Integer> activeAdvisoriesLimit;
  private final NullableUpdate<SpaceMemberAbout> about;

  private SpaceMemberUpdateCommand(@Nonnull Builder builder) {
    spaceMemberId = Objects.requireNonNull(builder.spaceMemberId);
    leftAt = builder.leftAt;
    activeAdvisoriesLimit = builder.activeAdvisoriesLimit;
    about = builder.about;
  }

  public static Builder newBuilder(@Nonnull SpaceMemberIdExt spaceMemberId) {
    return new Builder(spaceMemberId);
  }

  public @Nonnull SpaceMemberIdExt spaceMemberId() {
    return spaceMemberId;
  }

  public @Nullable NullableUpdate<Instant> leftAt() {
    return leftAt;
  }

  public @Nullable NonNullableUpdate<Integer> activeAdvisoriesLimit() {
    return activeAdvisoriesLimit;
  }

  public @Nullable NullableUpdate<SpaceMemberAbout> about() {
    return about;
  }

  public static final class Builder {

    private final SpaceMemberIdExt spaceMemberId;
    private NullableUpdate<Instant> leftAt;
    private NonNullableUpdate<Integer> activeAdvisoriesLimit;
    private NullableUpdate<SpaceMemberAbout> about;

    private Builder(@Nonnull SpaceMemberIdExt spaceMemberId) {
      this.spaceMemberId = spaceMemberId;
    }

    public Builder clearLeftAt() {
      this.leftAt = NullableUpdate.of(null);
      return this;
    }

    public Builder activeAdvisoriesLimit(int activeAdvisoriesLimit) {
      this.activeAdvisoriesLimit = NonNullableUpdate.of(activeAdvisoriesLimit);
      return this;
    }

    public Builder about(@Nullable SpaceMemberAbout about) {
      this.about = NullableUpdate.of(about);
      return this;
    }

    public SpaceMemberUpdateCommand build() {
      return new SpaceMemberUpdateCommand(this);
    }
  }
}
