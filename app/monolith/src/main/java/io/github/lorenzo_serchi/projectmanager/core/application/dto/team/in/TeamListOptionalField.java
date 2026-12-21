/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;

public enum TeamListOptionalField implements ListOptionalField {
  PUBLISHING_CONSENT,
  SPACE_ID,
  SPACE_NAME,
  MEMBERS,
  ASSIGNMENT,
}
