/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;

public enum AssignmentListOptionalField implements ListOptionalField {
  SPACE_ID,
  SPACE_NAME,
  TASK,
  TEAM,
  ADVISORS,
  LABELS,
}
