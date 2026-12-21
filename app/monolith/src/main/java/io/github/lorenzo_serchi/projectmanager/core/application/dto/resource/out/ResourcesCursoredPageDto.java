/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "ResourcesPage",
    description =
        "A cursored page of resources. More resources may be fetched via cursor-based pagination.")
public final class ResourcesCursoredPageDto extends CursoredPageDto<ResourceDto> {
  // this exists solely for OpenAPI documentation
}
