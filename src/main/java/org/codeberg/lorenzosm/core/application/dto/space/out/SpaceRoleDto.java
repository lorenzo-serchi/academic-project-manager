/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.space.out;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceRole", description = "Represents the role of a space member.")
public enum SpaceRoleDto implements ApplicationDto {
  ORGANIZER,
  ADVISOR,
  CANDIDATE
}
