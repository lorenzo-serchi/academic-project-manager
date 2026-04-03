/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.spacemember.out;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceRole",
    description = "Role of a space member.",
    enumeration = {"organizer", "advisor", "candidate"})
public enum SpaceRoleDto implements ApplicationDto {
  ORGANIZER,
  ADVISOR,
  CANDIDATE
}
