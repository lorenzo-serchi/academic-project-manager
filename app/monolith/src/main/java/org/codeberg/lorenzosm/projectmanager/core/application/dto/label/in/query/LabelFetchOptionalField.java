/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query;

public enum LabelFetchOptionalField {
  SPACE_ID,
  PARENT_ID,
  ANCESTORS,
  CHILDREN,
  ANCESTOR_CHILDREN,
  CAPABILITIES
}
