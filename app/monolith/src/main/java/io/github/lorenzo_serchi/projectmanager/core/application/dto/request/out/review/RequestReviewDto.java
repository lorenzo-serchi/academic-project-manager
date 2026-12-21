/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "RequestReview", description = "Represents the review performed for a request.")
public abstract sealed class RequestReviewDto implements ApplicationDto
    permits AssignmentProgressReviewRequestReviewDto,
        TaskAssignmentRequestReviewDto,
        TeamJoinRequestReviewDto,
        TeamVerificationRequestReviewDto {

  @Schema(description = "Reason given by the reviewer for denying the request.", readOnly = true)
  private final String reasonOfDenial;

  @Schema(description = "User information of the reviewer.", readOnly = true)
  private final @NotNull UserDto reviewer;

  @Schema(description = "Date the request was reviewed at.", readOnly = true)
  private final @NotNull Instant reviewedAt;

  protected <B extends Builder<B>> RequestReviewDto(@Nonnull Builder<B> builder) {
    this.reasonOfDenial = builder.reasonOfDenial;
    this.reviewer = builder.reviewer;
    this.reviewedAt = builder.reviewedAt;
  }

  public @Nullable String reasonOfDenial() {
    return reasonOfDenial;
  }

  public @Nonnull UserDto reviewer() {
    return reviewer;
  }

  public @Nonnull Instant reviewedAt() {
    return reviewedAt;
  }

  @Override
  public int hashCode() {
    return Objects.hash(reasonOfDenial, reviewer, reviewedAt);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof RequestReviewDto that)) return false;
    return Objects.equals(reasonOfDenial, that.reasonOfDenial)
        && Objects.equals(reviewer, that.reviewer)
        && Objects.equals(reviewedAt, that.reviewedAt);
  }

  public abstract static class Builder<B extends Builder<B>> {

    private String reasonOfDenial;
    private UserDto reviewer;
    private Instant reviewedAt;

    protected Builder() {}

    @SuppressWarnings("unchecked")
    public final B self() {
      return (B) this;
    }

    public B reasonOfDenial(@Nullable String reasonOfDenial) {
      this.reasonOfDenial = reasonOfDenial;
      return self();
    }

    public B reviewer(@Nonnull UserDto reviewer) {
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
