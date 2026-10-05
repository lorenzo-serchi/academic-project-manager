/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.out;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TopicsPage",
    description =
        "A cursored page of topics. More topics may be fetched via cursor-based pagination.")
public final class TopicsCursoredPageDto extends CursoredPageDto<TopicDto> {
  // this exists solely for OpenAPI documentation
}
