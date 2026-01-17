/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.assignment.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "AssignmentQuery", description = "Query to fetch an assignment.")
public record GetAssignmentRequest(

    @PathParam("id")
    @Parameter(description = "Identifier of the assignment.", required = true)
    @NotEmpty(message = "{assignment.get.assignment_id.blank}")
    @Nonnull String assignmentId) {}
