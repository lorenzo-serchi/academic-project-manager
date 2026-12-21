/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.command;

import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TeamCreation", description = "Payload to create a team.")
public record TeamCreationRequest(
    @Schema(description = "Identifier of the space to create the team in.", required = true)
        @NotBlank(message = "{team.creation.space_id.blank}")
        String spaceId,
    @Schema(
            description =
                "Determines if the team is discoverable by other space members that are not members.",
            defaultValue = DEFAULT_DISCOVERABLE_STRING)
        Boolean discoverable,
    @Schema(
            description =
                "Determines whether the creator of the team consents to publishing their contributions to the task for all space members to view.",
            defaultValue = DEFAULT_CREATOR_PUBLISHING_CONSENT_STRING)
        Boolean creatorPublishingConsent) {

  private static final String DEFAULT_DISCOVERABLE_STRING = "true";
  private static final String DEFAULT_CREATOR_PUBLISHING_CONSENT_STRING = "false";
  private static final boolean DEFAULT_DISCOVERABLE;
  private static final boolean DEFAULT_CREATOR_PUBLISHING_CONSENT;

  static {
    DEFAULT_DISCOVERABLE = Boolean.parseBoolean(DEFAULT_DISCOVERABLE_STRING);
    DEFAULT_CREATOR_PUBLISHING_CONSENT =
        Boolean.parseBoolean(DEFAULT_CREATOR_PUBLISHING_CONSENT_STRING);
  }

  public TeamCreationRequest {
    if (discoverable == null) {
      discoverable = DEFAULT_DISCOVERABLE;
    }
    if (creatorPublishingConsent == null) {
      creatorPublishingConsent = DEFAULT_CREATOR_PUBLISHING_CONSENT;
    }
  }
}
