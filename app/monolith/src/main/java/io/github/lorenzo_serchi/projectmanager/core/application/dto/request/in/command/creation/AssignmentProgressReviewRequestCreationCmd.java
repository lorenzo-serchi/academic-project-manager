/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;

public final class AssignmentProgressReviewRequestCreationCmd extends RequestCreationCmd {

  private final AssignmentIdExt assignmentId;

  private <B extends Builder<B>> AssignmentProgressReviewRequestCreationCmd(
      @Nonnull Builder<B> builder) {
    super(builder);
    this.assignmentId = Objects.requireNonNull(builder.assignmentId);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull AssignmentIdExt assignmentId() {
    return assignmentId;
  }

  public static class Builder<B extends Builder<B>> extends RequestCreationCmd.Builder<B> {

    private AssignmentIdExt assignmentId;

    public B assignmentId(@Nonnull AssignmentIdExt assignmentId) {
      this.assignmentId = assignmentId;
      return self();
    }

    @Override
    public @Nonnull AssignmentProgressReviewRequestCreationCmd build() {
      return new AssignmentProgressReviewRequestCreationCmd(this);
    }
  }
}
