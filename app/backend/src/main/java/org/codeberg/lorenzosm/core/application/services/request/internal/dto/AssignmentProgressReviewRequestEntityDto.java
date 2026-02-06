/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;

public final class AssignmentProgressReviewRequestEntityDto extends RequestEntityDto {

  private final AssignmentId assignmentId;

  public <B extends Builder<B>> AssignmentProgressReviewRequestEntityDto(
      @Nonnull Builder<B> builder) {
    super(builder);
    this.assignmentId = builder.assignmentId;
  }

  public static <B extends Builder<B>> Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nullable AssignmentId assignmentId() {
    return assignmentId;
  }

  public static class Builder<B extends Builder<B>> extends RequestEntityDto.Builder<B> {

    private AssignmentId assignmentId;

    public B assignmentId(@Nullable AssignmentId assignmentId) {
      this.assignmentId = assignmentId;
      return self();
    }

    @Override
    public @Nonnull AssignmentProgressReviewRequestEntityDto build() {
      return new AssignmentProgressReviewRequestEntityDto(this);
    }
  }
}
