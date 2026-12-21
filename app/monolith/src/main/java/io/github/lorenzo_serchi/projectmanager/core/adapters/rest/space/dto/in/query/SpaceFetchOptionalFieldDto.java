/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single space is included. Values (case-insensitive):
        • membership - Membership information of the user with respect to the space.
        • organizer - The organizer of the space.
        • preferences - The preferences of the space.
        • membership_capabilities - Capabilities the user has on the space in terms of membership.
        • update_capabilities - Capabilities the user has on the space in terms of changing its fields.
        • label_capabilities - Capabilities the user has on the space in terms of labels.
        • task_capabilities - Capabilities the user has on the space in terms of tasks.
        • team_capabilities - Capabilities the user has on the space in terms of teams.
        • announcement_capabilities - Capabilities the user has on the space in terms of announcements.
        • faq_capabilities - Capabilities the user has on the space in terms of FAQs.
        • announcement_stats - Statistics about announcements in the space.
        • label_stats - Statistics about labels in the space.
        • member_stats - Statistics about space members in the space.
        • faq_stats - Statistics about FAQs in the space.
        • task_stats - Statistics about tasks in the space.
        • team_stats - Statistics about teams in the space.
        • assignment_stats - Statistics about assignments in the space.""")
public enum SpaceFetchOptionalFieldDto {
  MEMBERSHIP,
  ORGANIZER,
  PREFERENCES,
  MEMBERSHIP_CAPABILITIES,
  UPDATE_CAPABILITIES,
  LABEL_CAPABILITIES,
  TASK_CAPABILITIES,
  TEAM_CAPABILITIES,
  ANNOUNCEMENT_CAPABILITIES,
  FAQ_CAPABILITIES,
  ANNOUNCEMENT_STATS,
  LABEL_STATS,
  MEMBER_STATS,
  FAQ_STATS,
  TASK_STATS,
  TEAM_STATS,
  ASSIGNMENT_STATS
}
