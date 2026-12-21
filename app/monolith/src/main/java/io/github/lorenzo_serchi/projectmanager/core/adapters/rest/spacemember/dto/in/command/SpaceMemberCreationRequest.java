/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.command;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceMemberCreation", description = "Payload to create a space member.")
public record SpaceMemberCreationRequest(
    @Schema(description = "Identifier of the space to create the space member in.", required = true)
        @NotBlank(message = "{space_member.creation.space_id.blank}")
        String spaceId,
    @Schema(description = "Role of the space member.", required = true)
        @NotNull(message = "{space_member.creation.role.required}")
        SpaceMemberCreationRoleDto role,
    @Schema(
            description =
                "Limit to the number of active advisories. Applicable if the space member is to be an advisor in the space.",
            defaultValue = DEFAULT_ACTIVE_ADVISORIES_LIMIT_STRING)
        @Max(
            value = SpaceMember.MAX_ACTIVE_ADVISORIES_LIMIT,
            message = "{space_member.creation.active_advisories_limit.too_large}")
        Integer activeAdvisoriesLimit,
    @Schema(
            description = "Password required to create a space member with the specified role.",
            required = true)
        @NotBlank(message = "{space_member.creation.password.blank}")
        String password) {

  private static final String DEFAULT_ACTIVE_ADVISORIES_LIMIT_STRING = "5";
  private static final int DEFAULT_ACTIVE_ADVISORIES_LIMIT =
      Integer.parseInt(DEFAULT_ACTIVE_ADVISORIES_LIMIT_STRING);

  public SpaceMemberCreationRequest {
    if (activeAdvisoriesLimit == null) {
      activeAdvisoriesLimit = DEFAULT_ACTIVE_ADVISORIES_LIMIT;
    }
  }
}
