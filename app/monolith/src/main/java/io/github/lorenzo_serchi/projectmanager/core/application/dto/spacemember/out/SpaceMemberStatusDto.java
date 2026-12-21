/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceMemberStatus", description = "Status of a space member.")
public enum SpaceMemberStatusDto implements ApplicationDto {
  ACTIVE,
  INACTIVE,
  LEFT
}
