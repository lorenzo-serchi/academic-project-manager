/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TopicListOptionalField",
    description =
        """
        Optional fields of each topic to request the inclusion of when a list is returned. Values (case-insensitive):
        • creator - Creator of the topic.
        • labels - Labels assigned to the topic.
        • root_messages - First page of root messages of the topic.""")
public enum TopicListOptionalFieldDto {
  CREATOR,
  LABELS,
  ROOT_MESSAGES
}
