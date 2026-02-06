/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in.review;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class ReviewTaskAssignmentRequestCmd extends ReviewRequestCmd {

  private final Set<UserId> advisorUserIds;

  private <B extends Builder<B>> ReviewTaskAssignmentRequestCmd(@Nonnull Builder<B> builder) {
    super(builder);
    this.advisorUserIds = Objects.requireNonNull(builder.advisorUserIds);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull Set<UserId> getAdvisorUserIds() {
    return advisorUserIds;
  }

  public static class Builder<B extends Builder<B>> extends ReviewRequestCmd.Builder<B> {

    private Set<UserId> advisorUserIds;

    public B advisorUserIds(@Nonnull Set<UserId> advisorUserIds) {
      this.advisorUserIds = advisorUserIds;
      return self();
    }

    public @Nonnull ReviewTaskAssignmentRequestCmd build() {
      return new ReviewTaskAssignmentRequestCmd(this);
    }
  }
}
