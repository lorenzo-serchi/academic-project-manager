/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "JoinSpaceRequestRole", description = "The roles a user can join a space with.")
public enum JoinSpaceRequestRoleDto {
  ADVISOR,
  CANDIDATE
}
