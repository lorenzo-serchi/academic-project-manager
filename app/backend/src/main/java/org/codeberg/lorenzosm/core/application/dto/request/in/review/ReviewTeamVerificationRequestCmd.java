/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in.review;

import jakarta.annotation.Nonnull;

public final class ReviewTeamVerificationRequestCmd extends ReviewRequestCmd {

  private <B extends Builder<B>> ReviewTeamVerificationRequestCmd(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public static class Builder<B extends Builder<B>> extends ReviewRequestCmd.Builder<B> {
    public @Nonnull ReviewTeamVerificationRequestCmd build() {
      return new ReviewTeamVerificationRequestCmd(this);
    }
  }
}
