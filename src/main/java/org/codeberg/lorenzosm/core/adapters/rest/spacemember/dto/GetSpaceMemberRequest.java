/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "SpaceMemberQuery", description = "Query to fetch a space member.")
public record GetSpaceMemberRequest(

    @PathParam("id")
    @Parameter(description = "Identifier of the space member.", required = true)
    @NotBlank(message = "{space_member.get.space_member_id.blank}")
    @Nonnull String spaceMemberId) {}
