/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review;

import jakarta.annotation.Nonnull;

public final class TeamVerificationRequestReviewCmd extends RequestReviewCmd {

  private <B extends Builder<B>> TeamVerificationRequestReviewCmd(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public static class Builder<B extends Builder<B>> extends RequestReviewCmd.Builder<B> {
    public @Nonnull TeamVerificationRequestReviewCmd build() {
      return new TeamVerificationRequestReviewCmd(this);
    }
  }
}
