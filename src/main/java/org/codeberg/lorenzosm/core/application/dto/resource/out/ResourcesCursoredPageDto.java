/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.out;

import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "ResourcesPage",
    description =
        "A cursored page of resources. More spaces may be fetched via cursor-based pagination.")
public class ResourcesCursoredPageDto extends CursoredPageDto<ResourceSummaryDto> {}
