/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestReviewDecisionTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = RequestReviewReq.DISCRIMINATOR_KEY)
@Schema(
    name = "RequestReviewCreation",
    description = "Payload to create a review of a request.",
    discriminatorProperty = RequestReviewReq.DISCRIMINATOR_KEY,
    discriminatorMapping = {
      @DiscriminatorMapping(
          value = RequestTypeDto.ASSIGNMENT_PROGRESS_REVIEW_KEY,
          schema = ReviewAssignmentProgressRequestReviewReq.class),
      @DiscriminatorMapping(
          value = RequestTypeDto.TEAM_JOIN_KEY,
          schema = TeamJoinRequestReviewReq.class),
      @DiscriminatorMapping(
          value = RequestTypeDto.TASK_ASSIGNMENT_KEY,
          schema = TaskAssignmentRequestReviewReq.class),
      @DiscriminatorMapping(
          value = RequestTypeDto.TEAM_VERIFICATION_KEY,
          schema = TeamVerificationRequestReviewReq.class)
    },
    oneOf = {
      ReviewAssignmentProgressRequestReviewReq.class,
      TeamJoinRequestReviewReq.class,
      TaskAssignmentRequestReviewReq.class,
      TeamVerificationRequestReviewReq.class
    })
public abstract sealed class RequestReviewReq
    permits ReviewAssignmentProgressRequestReviewReq,
        TaskAssignmentRequestReviewReq,
        TeamJoinRequestReviewReq,
        TeamVerificationRequestReviewReq {

  static final String DISCRIMINATOR_KEY = "type";

  @Parameter(description = "Type of decision for the request.", required = true)
  @NotNull(message = "{request_review.creation.decision_type.required}")
  private final RequestReviewDecisionTypeDto decisionType;

  @Parameter(description = "Reason for denying the request.")
  private final String reasonOfDenial;

  @Parameter(description = "Type of the request, target of the review.", required = true)
  @JsonProperty(DISCRIMINATOR_KEY)
  private String type;

  RequestReviewReq(
      @Nonnull RequestReviewDecisionTypeDto decisionType, @Nullable String reasonOfDenial) {
    this.decisionType = decisionType;
    this.reasonOfDenial = reasonOfDenial;
  }

  public @Nonnull RequestReviewDecisionTypeDto decisionType() {
    return Objects.requireNonNull(decisionType);
  }

  public @Nullable String reasonOfDenial() {
    return reasonOfDenial;
  }
}
