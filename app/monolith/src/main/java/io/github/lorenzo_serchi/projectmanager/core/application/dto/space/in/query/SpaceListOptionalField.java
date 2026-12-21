/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;

public enum SpaceListOptionalField implements ListOptionalField {
  MEMBERSHIP,
  ORGANIZER,
  PREFERENCES,
  ANNOUNCEMENT_STATS,
  LABEL_STATS,
  MEMBER_STATS,
  FAQ_STATS,
  TASK_STATS,
  TEAM_STATS,
  ASSIGNMENT_STATS
}
