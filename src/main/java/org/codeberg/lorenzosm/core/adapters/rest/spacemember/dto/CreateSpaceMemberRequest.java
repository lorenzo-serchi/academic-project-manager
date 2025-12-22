/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.JoinSpaceRequestRoleDto;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Request to create a space member.")
public record CreateSpaceMemberRequest(

    @Schema(description = "Identifier of the space to create the space member in.", required = true)
    @NotBlank(message = "{space_member.create.space_id.blank}")
    @Nonnull String spaceId,

    @Schema(description = "Role of the space member.", required = true)
    @NotNull(message = "{space_member.create.role.required}")
    @Nonnull JoinSpaceRequestRoleDto role,

    @Schema(description = "Maximum advisable tasks. Applicable if the space member is to be an advisor in the space.")
    @Max(value = SpaceMember.MAX_MAX_ADVISABLE_TASKS, message = "{space_member.create.max_advisable_tasks.too_large}")
    @Nullable Integer maxAdvisableTasks,

    @Schema(description = "Password required to create a space member with the specified role.", required = true)
    @NotBlank(message = "{space_member.create.password.blank}")
    @Nonnull String password) {}
