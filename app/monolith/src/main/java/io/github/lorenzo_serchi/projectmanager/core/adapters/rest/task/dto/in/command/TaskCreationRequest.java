/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TaskCreation", description = "Payload to create a task.")
public record TaskCreationRequest(
    @Schema(description = "Identifier of the space the task is to be created in.", required = true)
        @NotBlank(message = "{task.creation.space_id.blank}")
        String spaceId,
    @Schema(description = "Title of the task.", required = true)
        @NotBlank(message = "{task.creation.title.blank}")
        @Size(max = TaskTitle.MAX_LENGTH, message = "{task.creation.title.too_long}")
        String title,
    @Schema(description = "Statement of the task.", defaultValue = DEFAULT_STATEMENT_STRING)
        @Size(max = TaskStatement.MAX_LENGTH, message = "{task.creation.statement.too_long}")
        String statement,
    @Schema(
            description = "Determines if the task is drafted.",
            defaultValue = DEFAULT_DRAFTED_STRING)
        Boolean drafted,
    @Schema(description = "Set of identifiers of the labels to apply to the task.")
        Set<String> labelIds) {

  private static final String DEFAULT_STATEMENT_STRING = "";
  private static final String DEFAULT_DRAFTED_STRING = "true";
  private static final boolean DEFAULT_DRAFTED;

  static {
    DEFAULT_DRAFTED = Boolean.parseBoolean(DEFAULT_DRAFTED_STRING);
  }

  public TaskCreationRequest {
    if (statement == null) {
      statement = DEFAULT_STATEMENT_STRING;
    }
    if (drafted == null) {
      drafted = DEFAULT_DRAFTED;
    }
  }
}
