/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignmentprogressreview.dto;

import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record AssignmentProgressReviewFetchRequest(
    @PathParam("id")
        @Parameter(description = "Identifier of the assignment progress review.", required = true)
        String assignmentProgressReviewId) {}
