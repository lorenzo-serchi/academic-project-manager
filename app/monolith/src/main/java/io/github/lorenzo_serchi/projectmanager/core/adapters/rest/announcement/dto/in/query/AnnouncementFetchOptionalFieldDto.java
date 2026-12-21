/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AnnouncementFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single announcement is returned. Values (case-insensitive):
        • capabilities - Capabilities the user has on the announcement.""")
public enum AnnouncementFetchOptionalFieldDto {
  CAPABILITIES
}
