/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.resourcecomment.out;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "ResourceCommentsPage",
    description =
        "A cursored page of resource comments. More comments may be fetched via cursor-based pagination.")
public final class ResourceCommentsCursoredPageDto extends CursoredPageDto<ResourceCommentDto> {
  // this exists solely for OpenAPI documentation
}
