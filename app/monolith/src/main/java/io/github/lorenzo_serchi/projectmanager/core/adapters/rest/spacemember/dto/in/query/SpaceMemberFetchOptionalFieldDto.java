/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceMemberFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single space member is returned. Values (case-insensitive):
        • user - User information of the space member.
        • space_id - Identifier of the space of the space member.
        • about - About field of the space member.
        • capabilities - Capabilities the user has on the space member.""")
public enum SpaceMemberFetchOptionalFieldDto {
  USER,
  SPACE_ID,
  ABOUT,
  CAPABILITIES
}
