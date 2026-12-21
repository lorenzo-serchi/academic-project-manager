/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;

public enum LabelListOptionalField implements ListOptionalField {
  SPACE_ID,
  PARENT_ID,
  CHILDREN,
  ANCESTORS,
  ANCESTOR_CHILDREN
}
