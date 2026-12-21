/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamMemberListOptionalField",
    description =
        """
        Optional fields of each team member to request the inclusion of when a list is returned. Values (case-insensitive):
          • team_id - Identifier of the team of the team member.""")
public enum TeamMemberListOptionalFieldDto {
  TEAM_ID
}
