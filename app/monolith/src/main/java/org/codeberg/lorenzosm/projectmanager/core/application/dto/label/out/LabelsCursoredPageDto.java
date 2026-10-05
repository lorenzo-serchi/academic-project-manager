/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.label.out;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "LabelsPage",
    description =
        "A cursored page of labels. More labels may be fetched via cursor-based pagination.")
public final class LabelsCursoredPageDto extends CursoredPageDto<LabelDto> {
  // this exists solely for OpenAPI documentation
}
