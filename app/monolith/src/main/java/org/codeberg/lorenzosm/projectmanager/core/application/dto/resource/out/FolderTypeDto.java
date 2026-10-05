/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.out;

import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "FolderType", description = "Represents the type of a folder.")
public enum FolderTypeDto implements ApplicationDto {
  ROOT,
  HOME,
  TRASH,
  ARCHIVE,
  USER_CREATED
}
