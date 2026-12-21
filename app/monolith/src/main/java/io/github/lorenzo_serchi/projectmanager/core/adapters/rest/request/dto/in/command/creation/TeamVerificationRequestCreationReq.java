/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(
    name = "TeamVerificationRequestCreation",
    description =
        "Payload to create a team verification request. Directed to the space organizer. Type "
            + "(case-sensitive) is: "
            + RequestTypeDto.TEAM_VERIFICATION_KEY)
@JsonTypeName(RequestTypeDto.TEAM_VERIFICATION_KEY)
public final class TeamVerificationRequestCreationReq extends RequestCreationReq {

  @Parameter(description = "Identifier of the team to verify.", required = true)
  @NotBlank(message = "{request.team_verification.creation.team_id.blank}")
  private final String teamId;

  @JsonCreator
  public TeamVerificationRequestCreationReq(@Nonnull String message, @Nonnull String teamId) {
    super(message);
    this.teamId = teamId;
  }

  public @Nonnull String teamId() {
    return Objects.requireNonNull(teamId);
  }
}
