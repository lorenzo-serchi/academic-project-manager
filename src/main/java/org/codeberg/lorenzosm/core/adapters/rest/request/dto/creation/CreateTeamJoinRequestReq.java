/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import org.codeberg.lorenzosm.core.application.dto.request.out.TeamJoinRequestDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonTypeName(TeamJoinRequestDto.TYPE)
@Schema(
    name = "TeamJoinRequestCreation",
    description =
        "Payload to create a request to join a team. Directed to the team leader. Type "
            + "(case-sensitive) is: " + TeamJoinRequestDto.TYPE)
public final class CreateTeamJoinRequestReq extends CreateRequestReq {

  @Schema(description = "Identifier of the team.", required = true)
  @NotBlank(message = "{request.join_team.create.team_id.blank}")
  private final String teamId;

  @Schema(
      description = "The publishing consent in the team if the request is accepted.",
      defaultValue = "true")
  private final boolean publishingConsent;

  @JsonCreator
  public CreateTeamJoinRequestReq(
      @Nonnull String message,
      @Nonnull String teamId,
      @Nullable Boolean publishingConsent) {
    super(message);
    this.teamId = teamId;
    this.publishingConsent = publishingConsent != null ? publishingConsent : true;
  }

  public @Nonnull String teamId() {
    return teamId;
  }

  public boolean publishingConsent() {
    return publishingConsent;
  }
}
