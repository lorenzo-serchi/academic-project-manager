/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.assignment.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "AddAdvisorToAssignmentPayload")
public record AddAdvisorToAssignmentRequest(

  @Schema(description = "User identifier of the advisor to add to the assignment.")
  @NotBlank(message = "{assignment.add_advisor.advisor_id.blank}")
  @Nonnull String advisorUserId) {}
