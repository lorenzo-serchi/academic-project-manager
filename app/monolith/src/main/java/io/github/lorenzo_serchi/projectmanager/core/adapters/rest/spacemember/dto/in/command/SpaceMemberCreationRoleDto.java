/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.command;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceMemberCreationRole", description = "The roles a user can join a space with.")
public enum SpaceMemberCreationRoleDto {
  ADVISOR,
  CANDIDATE
}
