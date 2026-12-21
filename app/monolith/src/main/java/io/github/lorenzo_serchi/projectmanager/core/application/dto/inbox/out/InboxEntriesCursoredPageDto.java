/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.InboxEntryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "UpdatesPage",
    description =
        "A cursored page of inbox entries. More updates may be fetched via cursor-based pagination.")
public final class InboxEntriesCursoredPageDto extends CursoredPageDto<InboxEntryDto> {
  // this exists solely for OpenAPI documentation
}
