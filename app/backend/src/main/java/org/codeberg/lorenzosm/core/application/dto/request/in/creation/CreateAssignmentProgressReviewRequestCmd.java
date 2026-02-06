/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in.creation;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;

public final class CreateAssignmentProgressReviewRequestCmd extends CreateRequestCmd {

  private final AssignmentId assignmentId;

  private <B extends Builder<B>> CreateAssignmentProgressReviewRequestCmd(
      @Nonnull Builder<B> builder) {
    super(builder);
    this.assignmentId = Objects.requireNonNull(builder.assignmentId);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull AssignmentId assignmentId() {
    return assignmentId;
  }

  public static class Builder<B extends Builder<B>> extends CreateRequestCmd.Builder<B> {

    private AssignmentId assignmentId;

    public B assignmentId(@Nonnull AssignmentId assignmentId) {
      this.assignmentId = assignmentId;
      return self();
    }

    @Override
    public @Nonnull CreateAssignmentProgressReviewRequestCmd build() {
      return new CreateAssignmentProgressReviewRequestCmd(this);
    }
  }
}
