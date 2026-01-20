/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.out.review;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "RequestReview", description = "Represents the review performed for a request.")
public abstract sealed class RequestReviewDto implements ApplicationDto
    permits AssignmentProgressReviewRequestReviewDto,
        TaskAssignmentRequestReviewDto,
        TeamJoinRequestReviewDto,
        TeamVerificationRequestReviewDto {

  @Schema(description = "Reason given by the reviewer for denying the request.", readOnly = true)
  private final String reasonOfDenial;

  @Schema(description = "Summary user information of the reviewer.", readOnly = true)
  private final @NotNull UserSummaryDto reviewer;

  @Schema(description = "Date the request was reviewed at.", readOnly = true)
  private final @NotNull Instant reviewedAt;

  protected <B extends Builder<B>> RequestReviewDto(@Nonnull Builder<B> builder) {
    this.reasonOfDenial = builder.reasonOfDenial;
    this.reviewer = builder.reviewer;
    this.reviewedAt = builder.reviewedAt;
  }

  public @Nullable String getReasonOfDenial() {
    return reasonOfDenial;
  }

  public @Nonnull UserSummaryDto getReviewer() {
    return reviewer;
  }

  public @Nonnull Instant getReviewedAt() {
    return reviewedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof RequestReviewDto that)) return false;
    return Objects.equals(reasonOfDenial, that.reasonOfDenial)
        && Objects.equals(reviewer, that.reviewer)
        && Objects.equals(reviewedAt, that.reviewedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(reasonOfDenial, reviewer, reviewedAt);
  }

  public abstract static class Builder<B extends Builder<B>> {

    private String reasonOfDenial;
    private UserSummaryDto reviewer;
    private Instant reviewedAt;

    protected Builder() {}

    @SuppressWarnings("unchecked")
    protected B self() {
      return (B) this;
    }

    public B reasonOfDenial(@Nullable String reasonOfDenial) {
      this.reasonOfDenial = reasonOfDenial;
      return self();
    }

    public B reviewer(@Nonnull UserSummaryDto reviewer) {
      this.reviewer = reviewer;
      return self();
    }

    public B reviewedAt(@Nonnull Instant reviewedAt) {
      this.reviewedAt = reviewedAt;
      return self();
    }

    public abstract @Nonnull RequestReviewDto build();
  }
}
