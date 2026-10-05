/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListOptionalField;

public enum LabelListOptionalField implements ListOptionalField {
  SPACE_ID,
  PARENT_ID,
  CHILDREN,
  ANCESTORS,
  ANCESTOR_CHILDREN
}
