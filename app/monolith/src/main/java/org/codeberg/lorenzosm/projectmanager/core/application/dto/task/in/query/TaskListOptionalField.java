/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.task.in.query;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListOptionalField;

public enum TaskListOptionalField implements ListOptionalField {
  CREATOR,
  ASSIGNMENT,
  SPACE_ID,
  SPACE_NAME,
  LABELS
}
