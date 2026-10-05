/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.ListOptionalField;

public enum TeamListOptionalField implements ListOptionalField {
  PUBLISHING_CONSENT,
  SPACE_ID,
  SPACE_NAME,
  MEMBERS,
  ASSIGNMENT,
}
