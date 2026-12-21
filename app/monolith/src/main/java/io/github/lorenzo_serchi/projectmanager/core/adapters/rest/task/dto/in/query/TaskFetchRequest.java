/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TaskFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the task.", required = true)
        String taskId,
    @Valid @BeanParam TaskFetchOptionsDto fetchOptions) {

  public static @Nonnull TaskFetchRequest ofDefault(@Nonnull String taskId) {
    return new TaskFetchRequest(taskId, TaskFetchOptionsDto.ofDefault());
  }
}
