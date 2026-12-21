/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TasksPage",
    description =
        "A cursored page of tasks. More tasks may be fetched via cursor-based pagination.")
public final class TasksCursoredPageDto extends CursoredPageDto<TaskDto> {
  // this exists solely for OpenAPI documentation
}
