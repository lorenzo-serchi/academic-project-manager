/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamsPage",
    description =
        "A cursored page of teams. More teams may be fetched via cursor-based pagination.")
public final class TeamsCursoredPageDto extends CursoredPageDto<TeamDto> {
  // this exists solely for OpenAPI documentation
}
