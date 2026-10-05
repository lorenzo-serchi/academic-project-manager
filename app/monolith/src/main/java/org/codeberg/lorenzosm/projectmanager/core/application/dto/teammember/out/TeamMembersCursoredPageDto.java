/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.out;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamMembersPage",
    description =
        "A cursored page of team members. More members may be fetched via cursor-based pagination.")
public class TeamMembersCursoredPageDto extends CursoredPageDto<TeamMemberDto> {
  // this exists solely for OpenAPI documentation
}
