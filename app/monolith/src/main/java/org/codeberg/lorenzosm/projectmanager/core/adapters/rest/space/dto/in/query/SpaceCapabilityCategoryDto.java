/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.space.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceCapabilityCategory")
public enum SpaceCapabilityCategoryDto {
  MEMBERSHIP,
  UPDATE,
  LABEL,
  TASK,
  TEAM,
  ANNOUNCEMENT,
  FAQ
}
