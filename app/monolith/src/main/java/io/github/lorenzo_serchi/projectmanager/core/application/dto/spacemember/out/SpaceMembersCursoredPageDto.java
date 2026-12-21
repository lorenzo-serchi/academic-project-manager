/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceMembersPage",
    description =
        "A cursored page of space members. More space members may be fetched via cursor-based pagination.")
public final class SpaceMembersCursoredPageDto extends CursoredPageDto<SpaceMemberDto> {
  // this exists solely for OpenAPI documentation
}
