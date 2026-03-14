/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.team.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TeamCreation", description = "Payload to create a team.")
public record CreateTeamRequest(

    @Schema(description = "Identifier of the space to create the team in.", required = true)
    @NotBlank(message = "{team.create.space_id.blank}")
    @Nonnull String spaceId,

    @Schema(
        description =
            "Determines if the team is discoverable by other space members that are not members.",
        defaultValue = "true")
    @Nonnull Boolean discoverable,

    @Schema(
        description =
            "Determines whether the creator of the team consents to publishing their contributions to the task for all space members to view.",
        defaultValue = "false")
    @Nonnull Boolean creatorPublishingConsent) {

  public CreateTeamRequest {
    if (discoverable == null) {
      discoverable = true;
    }
    if (creatorPublishingConsent == null) {
      creatorPublishingConsent = false;
    }
  }
}
