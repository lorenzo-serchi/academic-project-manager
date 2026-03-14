/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.space.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceCreation", description = "Payload to create a space.")
public record CreateSpaceRequest(

    @Schema(description = "Name of the space.", required = true)
    @NotBlank(message = "{space.create.name.blank}")
    @Size(max = SpaceName.MAX_TEXT_LENGTH, message = "{space.create.name.too_long}")
    @Nonnull String name,

    @Schema(description = "Description of the space", defaultValue = "")
    @Size(
        max = SpaceDescription.MAX_TEXT_LENGTH,
        message = "{space.create.description.too_long}")
    @Nonnull String description,

    @Schema(
        description =
            "Determines if students may join the space and if new teams or assignments may be created.",
        defaultValue = "false")
    @Nonnull Boolean locked,

    @Schema(
        description =
            "Determines if the space can be discovered by a user that is not a member when listing spaces.",
        defaultValue = "true")
    @Nonnull Boolean discoverable,

    @Schema(
        description = "Password required by users joining the space as candidates.",
        required = true)
    @NotBlank(message = "{space.create.candidate_password.blank}")
    @Nonnull String candidatePassword,

    @Schema(
        description = "Password required by users joining the space as advisors.",
        required = true)
    @NotBlank(message = "{space.create.candidate_password.blank}")
    @Nonnull String advisorPassword) {

  public CreateSpaceRequest {
    if (description == null) {
      description = "";
    }
    if (locked == null) {
      locked = false;
    }
    if (discoverable == null) {
      discoverable = true;
    }
  }
}
