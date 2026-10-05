/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListOptionalField;

public enum AssignmentListOptionalField implements ListOptionalField {
  SPACE_ID,
  SPACE_NAME,
  TASK,
  TEAM,
  ADVISORS,
  LABELS,
}
