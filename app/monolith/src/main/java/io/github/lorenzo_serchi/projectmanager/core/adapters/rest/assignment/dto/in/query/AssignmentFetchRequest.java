/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record AssignmentFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the assignment.", required = true)
        String assignmentId,
    @Valid @BeanParam AssignmentFetchOptionsDto fetchOptions) {

  public static @Nonnull AssignmentFetchRequest ofDefault(@Nonnull String assignmentId) {
    return new AssignmentFetchRequest(assignmentId, AssignmentFetchOptionsDto.ofDefault());
  }
}
