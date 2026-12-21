/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = RequestCreationReq.DISCRIMINATOR_KEY)
@Schema(
    name = "RequestCreation",
    description = "Payload to create a request in a space.",
    discriminatorProperty = RequestCreationReq.DISCRIMINATOR_KEY,
    discriminatorMapping = {
      @DiscriminatorMapping(
          value = RequestTypeDto.ASSIGNMENT_PROGRESS_REVIEW_KEY,
          schema = AssignmentProgressReviewRequestCreationReq.class),
      @DiscriminatorMapping(
          value = RequestTypeDto.TEAM_JOIN_KEY,
          schema = TeamJoinRequestCreationReq.class),
      @DiscriminatorMapping(
          value = RequestTypeDto.TASK_ASSIGNMENT_KEY,
          schema = TaskAssignmentRequestCreationReq.class),
      @DiscriminatorMapping(
          value = RequestTypeDto.TEAM_VERIFICATION_KEY,
          schema = TeamVerificationRequestCreationReq.class)
    },
    oneOf = {
      AssignmentProgressReviewRequestCreationReq.class,
      TeamJoinRequestCreationReq.class,
      TaskAssignmentRequestCreationReq.class,
      TeamVerificationRequestCreationReq.class
    })
public abstract sealed class RequestCreationReq
    permits AssignmentProgressReviewRequestCreationReq,
        TeamJoinRequestCreationReq,
        TaskAssignmentRequestCreationReq,
        TeamVerificationRequestCreationReq {

  static final String DISCRIMINATOR_KEY = "type";

  @Schema(description = "Message of the request.", required = true)
  @NotBlank(message = "{request.creation.message.blank}")
  @Size(max = RequestMessage.MAX_LENGTH, message = "{request.creation.message.too_long}")
  private final String message;

  // FIXME [api] why is this here?
  @Schema(description = "Type of the request.", required = true)
  @JsonProperty(DISCRIMINATOR_KEY)
  private String type;

  protected RequestCreationReq(@Nonnull String message) {
    this.message = message;
  }

  public @Nonnull String message() {
    return Objects.requireNonNull(message);
  }
}
