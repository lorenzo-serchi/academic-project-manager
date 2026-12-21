/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamListOptionalField",
    description =
        """
        Optional fields of each team to request the inclusion of when a list is returned. Values (case-insensitive):
        • publishing_consent - Whether all members have given publishing consent.
        • space_id - Identifier of the space of the team.
        • space_name - Name of the space of the team.
        • members - Members of the team.
        • assignment - Assignment of the team.""")
public enum TeamListOptionalFieldDto {
  PUBLISHING_CONSENT,
  SPACE_ID,
  SPACE_NAME,
  MEMBERS,
  ASSIGNMENT,
}
