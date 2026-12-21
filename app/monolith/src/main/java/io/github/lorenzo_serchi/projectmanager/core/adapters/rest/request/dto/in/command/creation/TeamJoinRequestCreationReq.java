/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamJoinRequestCreation",
    description =
        "Payload to create a request to join a team. Directed to the team leader. Type "
            + "(case-sensitive) is: "
            + RequestTypeDto.TEAM_JOIN_KEY)
@JsonTypeName(RequestTypeDto.TEAM_JOIN_KEY)
public final class TeamJoinRequestCreationReq extends RequestCreationReq {

  private static final String DEFAULT_PUBLISHING_CONSENT_STRING = "true";
  private static final boolean DEFAULT_PUBLISHING_CONSENT;

  static {
    DEFAULT_PUBLISHING_CONSENT = Boolean.parseBoolean(DEFAULT_PUBLISHING_CONSENT_STRING);
  }

  @Schema(description = "Identifier of the team.", required = true)
  @NotBlank(message = "{request.join_team.creation.team_id.blank}")
  private final String teamId;

  @Schema(
      description = "The publishing consent in the team if the request is accepted.",
      defaultValue = DEFAULT_PUBLISHING_CONSENT_STRING)
  private final Boolean publishingConsent;

  @JsonCreator
  public TeamJoinRequestCreationReq(
      @Nonnull String message, @Nonnull String teamId, @Nullable Boolean publishingConsent) {
    super(message);
    this.teamId = teamId;
    this.publishingConsent =
        publishingConsent != null ? publishingConsent : DEFAULT_PUBLISHING_CONSENT;
  }

  public @Nonnull String teamId() {
    return Objects.requireNonNull(teamId);
  }

  public boolean publishingConsent() {
    return Objects.requireNonNull(publishingConsent);
  }
}
