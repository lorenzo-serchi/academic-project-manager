/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.query;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListOptionalField;

public enum ResourceListOptionalField implements ListOptionalField {
  CREATOR,
  ASSIGNMENT_ID,
  ASSIGNMENT_SCORE,
  TASK_TITLE,
  LABELS,
  CHILDREN,
  PARENT_ID,
  ANCESTORS,
  ANCESTOR_CHILDREN,
}
