/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.out;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "UserRole",
    description = "A role of a user.",
    enumeration = {"admin", "professor", "student"})
public enum RoleDto implements ApplicationDto {
  ADMIN,
  PROFESSOR,
  STUDENT,
}
