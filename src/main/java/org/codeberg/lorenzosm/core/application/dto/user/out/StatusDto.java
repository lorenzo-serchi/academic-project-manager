/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.out;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;

public enum StatusDto implements ApplicationDto {
  PROFILE_INCOMPLETE,
  ROLE_CHANGE_PENDING
}
