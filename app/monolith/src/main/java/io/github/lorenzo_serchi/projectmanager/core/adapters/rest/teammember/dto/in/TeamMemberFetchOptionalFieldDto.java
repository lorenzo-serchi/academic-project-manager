/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamMemberFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single team member is returned. Values (case-insensitive):
        • team_id - Identifier of the team of the team member.
        • capabilities - Capabilities the user has on the team member.""")
public enum TeamMemberFetchOptionalFieldDto {
  TEAM_ID,
  CAPABILITIES
}
