/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "ResourceActionsPage",
    description =
        "A cursored page of resource actions. More resource actions may be fetched via cursor-based pagination.")
public final class ResourceActionsCursoredPageDto extends CursoredPageDto<ResourceActionDto> {
  // this exists solely for OpenAPI documentation
}
