/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceMemberListOptionalField",
    description =
        """
        Optional fields of each space member to request the inclusion of when a list is returned. Values (case-insensitive):
        • user - User information of the space member.
        • space_id - Identifier of the space of the space member.
        • about - About field of the space member.""")
public enum SpaceMemberListOptionalFieldDto {
  USER,
  SPACE_ID,
  ABOUT
}
