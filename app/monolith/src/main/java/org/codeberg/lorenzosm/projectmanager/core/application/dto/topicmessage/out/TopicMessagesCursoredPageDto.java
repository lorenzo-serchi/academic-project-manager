/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.out;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TopicMessagesPage",
    description =
        "A cursored page of topic messages. More messages may be fetched via cursor-based pagination.")
public final class TopicMessagesCursoredPageDto extends CursoredPageDto<TopicMessageDto> {
  // this exists solely for OpenAPI documentation
}
