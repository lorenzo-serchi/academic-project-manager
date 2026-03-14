/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "TaskQuery", description = "Query to fetch a task.")
public record GetTaskRequest(

    @PathParam("id")
    @Parameter(description = "Identifier of the task.", required = true)
    @NotEmpty(message = "{task.get.task_id.blank}")
    @Nonnull String taskId,

    @QueryParam("include_assignment")
    @Parameter(description = "Whether to include assignment information of the task.")
    @DefaultValue("true")
    @Nonnull Boolean includeAssignment) {

  public GetTaskRequest {
    if (includeAssignment == null) {
      includeAssignment = true;
    }
  }
}
