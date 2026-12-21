/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceCreation", description = "Payload to create a space.")
public record SpaceCreationRequest(
    @Schema(description = "Name of the space.", required = true)
        @NotBlank(message = "{space.creation.name.blank}")
        @Size(max = SpaceName.MAX_LENGTH, message = "{space.creation.name.too_long}")
        String name,
    @Schema(description = "Description of the space", defaultValue = DEFAULT_DESCRIPTION)
        @Size(max = SpaceDescription.MAX_LENGTH, message = "{space.creation.description.too_long}")
        String description,
    @Schema(
            description =
                "Determines if students may join the space and if new teams or assignments may be created.",
            defaultValue = DEFAULT_LOCKED_STRING)
        Boolean locked,
    @Schema(
            description =
                "Determines if the space can be discovered by a user that is not a member when listing spaces.",
            defaultValue = DEFAULT_DISCOVERABLE_STRING)
        Boolean discoverable,
    @Schema(
            description = "Password required by users joining the space as candidates.",
            required = true)
        @NotBlank(message = "{space.creation.candidate_password.blank}")
        String candidatePassword,
    @Schema(
            description = "Password required by users joining the space as advisors.",
            required = true)
        @NotBlank(message = "{space.creation.candidate_password.blank}")
        String advisorPassword) {

  private static final String DEFAULT_LOCKED_STRING = "false";
  private static final String DEFAULT_DISCOVERABLE_STRING = "false";
  private static final String DEFAULT_DESCRIPTION = "";
  private static final boolean DEFAULT_LOCKED;
  private static final boolean DEFAULT_DISCOVERABLE;

  static {
    DEFAULT_LOCKED = Boolean.parseBoolean(DEFAULT_LOCKED_STRING);
    DEFAULT_DISCOVERABLE = Boolean.parseBoolean(DEFAULT_DISCOVERABLE_STRING);
  }

  public SpaceCreationRequest {
    if (description == null) {
      description = DEFAULT_DESCRIPTION;
    }
    if (locked == null) {
      locked = DEFAULT_LOCKED;
    }
    if (discoverable == null) {
      discoverable = DEFAULT_DISCOVERABLE;
    }
  }
}
