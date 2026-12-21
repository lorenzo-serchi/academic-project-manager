/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TopicMessageFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single topic message is returned. Values (case-insensitive):
        • capabilities - Capabilities the user has on the message.""")
public enum TopicMessageFetchOptionalFieldDto {
  CAPABILITIES
}
