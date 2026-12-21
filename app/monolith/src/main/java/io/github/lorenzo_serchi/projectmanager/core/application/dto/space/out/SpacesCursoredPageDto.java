/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpacesPage",
    description =
        "A cursored page of spaces. More spaces may be fetched via cursor-based pagination.")
public final class SpacesCursoredPageDto extends CursoredPageDto<SpaceDto> {
  // this exists solely for OpenAPI documentation
}
