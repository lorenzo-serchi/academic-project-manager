/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "InboxFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single Inbox is returned. Values (case-insensitive):
        • subscriptions - The inbox's active and disabled subscriptions.""")
public enum InboxFetchOptionalFieldDto {
  SUBSCRIPTIONS
}
