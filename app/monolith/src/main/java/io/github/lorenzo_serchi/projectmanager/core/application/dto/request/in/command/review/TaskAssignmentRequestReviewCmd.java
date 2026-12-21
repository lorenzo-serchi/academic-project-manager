/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class TaskAssignmentRequestReviewCmd extends RequestReviewCmd {

  private final Set<UserIdExt> advisorUserIds;

  private <B extends Builder<B>> TaskAssignmentRequestReviewCmd(@Nonnull Builder<B> builder) {
    super(builder);
    this.advisorUserIds = Objects.requireNonNull(builder.advisorUserIds);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull Set<UserIdExt> getAdvisorUserIds() {
    return advisorUserIds;
  }

  public static class Builder<B extends Builder<B>> extends RequestReviewCmd.Builder<B> {

    private Set<UserIdExt> advisorUserIds;

    public B advisorUserIds(@Nonnull Set<UserIdExt> advisorUserIds) {
      this.advisorUserIds = advisorUserIds;
      return self();
    }

    public @Nonnull TaskAssignmentRequestReviewCmd build() {
      return new TaskAssignmentRequestReviewCmd(this);
    }
  }
}
