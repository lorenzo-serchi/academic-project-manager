/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.spacemember.out;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Tag(name = "JoinSpaceRequestRole", description = "Represents the roles a user can join a space as.")
public enum JoinSpaceRequestRoleDto implements ApplicationDto {
  ADVISOR,
  CANDIDATE
}
