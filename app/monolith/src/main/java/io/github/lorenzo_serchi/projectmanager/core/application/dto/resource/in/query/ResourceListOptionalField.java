/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;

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
