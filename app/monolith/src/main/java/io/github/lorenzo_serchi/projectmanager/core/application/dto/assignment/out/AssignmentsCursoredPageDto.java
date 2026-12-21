/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentsPage",
    description =
        "A cursored page of assignments. More assignments may be fetched via cursor-based pagination.")
public final class AssignmentsCursoredPageDto extends CursoredPageDto<AssignmentDto> {
  // this exists solely for OpenAPI documentation
}
