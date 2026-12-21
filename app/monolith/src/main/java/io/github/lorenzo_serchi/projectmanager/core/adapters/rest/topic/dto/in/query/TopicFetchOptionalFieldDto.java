/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TopicFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single topic is returned. Values (case-insensitive):
        • creator - Creator of the topic.
        • labels - Labels assigned to the topic.
        • root_messages - First page of root messages of the topic.
        • capabilities - Capabilities the user has on the topic.""")
public enum TopicFetchOptionalFieldDto {
  CREATOR,
  LABELS,
  ROOT_MESSAGES,
  CAPABILITIES
}
