/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.command;

import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "AssignAdvisorPayload", description = "Payload to add an advisor to an assignment.")
public record AdvisorAssignmentRequest(
    @Schema(description = "Identifier of the advisor to add to the assignment.")
        @NotBlank(message = "{assignment.add_advisor.advisor_id.blank}")
        String advisorId) {}
