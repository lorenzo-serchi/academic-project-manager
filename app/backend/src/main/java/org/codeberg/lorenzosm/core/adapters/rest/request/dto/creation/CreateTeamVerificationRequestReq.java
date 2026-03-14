/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import org.codeberg.lorenzosm.core.application.dto.request.out.TeamVerificationRequestDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonTypeName(TeamVerificationRequestDto.TYPE)
@Schema(
    name = "TeamVerificationRequestCreation",
    description =
        "Payload to create a team verification request. Directed to the space organizer. Type "
            + "(case-sensitive) is: "
            + TeamVerificationRequestDto.TYPE)
public final class CreateTeamVerificationRequestReq extends CreateRequestReq {

  @Schema(description = "Identifier of the team to verify.", required = true)
  @NotBlank(message = "{request.team_verification.create.team_id.blank}")
  private final String teamId;

  @JsonCreator
  public CreateTeamVerificationRequestReq(
      @Nonnull String spaceId, @Nonnull String message, @Nonnull String teamId) {
    super(message);
    this.teamId = teamId;
  }

  public @Nonnull String teamId() {
    return teamId;
  }
}
