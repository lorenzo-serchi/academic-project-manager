/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto.review;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.core.application.dto.request.RequestReviewDecisionTypeDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.AssignmentProgressReviewRequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TaskAssignmentRequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TeamJoinRequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TeamVerificationRequestDto;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = ReviewRequestReq.DISCRIMINATOR_KEY)
@Schema(
    name = "RequestReviewCreation",
    description = "Payload to create a review of a request.",
    discriminatorProperty = ReviewRequestReq.DISCRIMINATOR_KEY,
    discriminatorMapping = {
      @DiscriminatorMapping(
          value = AssignmentProgressReviewRequestDto.TYPE,
          schema = ReviewAssignmentProgressReviewRequestReq.class),
      @DiscriminatorMapping(
          value = TeamJoinRequestDto.TYPE,
          schema = ReviewTeamJoinRequestReq.class),
      @DiscriminatorMapping(
          value = TaskAssignmentRequestDto.TYPE,
          schema = ReviewTaskAssignmentRequestReq.class),
      @DiscriminatorMapping(
          value = TeamVerificationRequestDto.TYPE,
          schema = ReviewTeamVerificationRequestReq.class)
    },
    oneOf = {
      ReviewAssignmentProgressReviewRequestReq.class,
      ReviewTeamJoinRequestReq.class,
      ReviewTaskAssignmentRequestReq.class,
      ReviewTeamVerificationRequestReq.class
    })
public abstract sealed class ReviewRequestReq
    permits ReviewAssignmentProgressReviewRequestReq,
        ReviewTaskAssignmentRequestReq,
        ReviewTeamJoinRequestReq,
        ReviewTeamVerificationRequestReq {

  static final String DISCRIMINATOR_KEY = "type";

  @Schema(description = "Type of decision for the request.", required = true)
  @NotNull(message = "{request_review.create.decision_type.required}")
  private final RequestReviewDecisionTypeDto decisionType;

  @Schema(description = "Reason for denying the request.")
  private final String reasonOfDenial;

  ReviewRequestReq(RequestReviewDecisionTypeDto decisionType, String reasonOfDenial) {
    this.decisionType = decisionType;
    this.reasonOfDenial = reasonOfDenial;
  }

  public @Nonnull RequestReviewDecisionTypeDto decisionType() {
    return decisionType;
  }

  public @Nullable String getReasonOfDenial() {
    return reasonOfDenial;
  }
}
