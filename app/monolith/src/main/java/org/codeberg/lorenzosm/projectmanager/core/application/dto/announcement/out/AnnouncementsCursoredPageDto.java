/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.out;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AnnouncementsPage",
    description =
        "A cursored page of announcements. More announcements may be fetched via cursor-based pagination.")
public final class AnnouncementsCursoredPageDto extends CursoredPageDto<AnnouncementDto> {
  // this exists solely for OpenAPI documentation
}
