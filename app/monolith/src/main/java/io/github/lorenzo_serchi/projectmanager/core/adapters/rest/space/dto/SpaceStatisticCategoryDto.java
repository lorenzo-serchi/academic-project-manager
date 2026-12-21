/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceStatisticCategory",
    description =
        """
        Categories of space statistics. Values (case-insensitive):
        • announcement - Stats about announcements in a space.
        • label - Stats about labels in a space.
        • member - Stats about space members in a space.
        • faq - Stats about FAQs in a space.
        • task - Stats about tasks in a space.
        • team - Stats about teams in a space.
        • assignment - Stats about assignments in a space.""")
public enum SpaceStatisticCategoryDto {
  ANNOUNCEMENT,
  LABEL,
  MEMBER,
  FAQ,
  TASK,
  TEAM,
  ASSIGNMENT
}
