/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.codeberg.lorenzosm.core.application.dto.request.out.AssignmentProgressReviewRequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TaskAssignmentRequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TeamJoinRequestDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TeamVerificationRequestDto;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = CreateRequestReq.DISCRIMINATOR_KEY)
@Schema(
    name = "RequestCreation",
    description = "Payload to create a request in a space.",
    discriminatorProperty = CreateRequestReq.DISCRIMINATOR_KEY,
    discriminatorMapping = {
      @DiscriminatorMapping(
          value = AssignmentProgressReviewRequestDto.TYPE,
          schema = CreateAssignmentProgressReviewRequestReq.class),
      @DiscriminatorMapping(
          value = TeamJoinRequestDto.TYPE,
          schema = CreateTeamJoinRequestReq.class),
      @DiscriminatorMapping(
          value = TaskAssignmentRequestDto.TYPE,
          schema = CreateTaskAssignmentRequestReq.class),
      @DiscriminatorMapping(
          value = TeamVerificationRequestDto.TYPE,
          schema = CreateTeamVerificationRequestReq.class)
    },
    oneOf = {
      CreateAssignmentProgressReviewRequestReq.class,
      CreateTeamJoinRequestReq.class,
      CreateTaskAssignmentRequestReq.class,
      CreateTeamVerificationRequestReq.class
    })
public abstract sealed class CreateRequestReq
    permits CreateAssignmentProgressReviewRequestReq,
        CreateTeamJoinRequestReq,
        CreateTaskAssignmentRequestReq,
        CreateTeamVerificationRequestReq {

  static final String DISCRIMINATOR_KEY = "type";

  @Schema(description = "Type of the request.", required = true)
  private String type;

  @Schema(description = "Message of the request.", required = true)
  @NotBlank(message = "{request.create.message.blank}")
  @Size(max = RequestMessage.MAX_TEXT_LENGTH, message = "{request.create.message.too_long}")
  private final String message;

  protected CreateRequestReq(@Nonnull String message) {
    this.message = message;
  }

  public @Nonnull String message() {
    return message;
  }
}
