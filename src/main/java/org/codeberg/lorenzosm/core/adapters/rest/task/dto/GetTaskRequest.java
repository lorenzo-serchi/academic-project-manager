/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record GetTaskRequest(

    @PathParam("id")
    @Parameter(description = "Identifier of the task.", required = true)
    @NotEmpty(message = "{task.get.task_id.blank}")
    @Nonnull String taskId) {}