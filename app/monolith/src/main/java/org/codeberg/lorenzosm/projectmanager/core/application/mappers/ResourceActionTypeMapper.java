/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourceaction.out.ResourceActionTypeDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionType;

@ApplicationScoped
public class ResourceActionTypeMapper {

  public @Nonnull ResourceActionTypeDto toDto(@Nonnull ResourceActionType type) {
    return switch (type) {
      case ARCHIVE -> ResourceActionTypeDto.ARCHIVE;
      case CREATE -> ResourceActionTypeDto.CREATE;
      case RENAME -> ResourceActionTypeDto.RENAME;
      case MOVE -> ResourceActionTypeDto.MOVE;
      case DELETE -> ResourceActionTypeDto.DELETE;
    };
  }

  public @Nonnull ResourceActionType toDomain(@Nonnull ResourceActionTypeDto typeDto) {
    return switch (typeDto) {
      case ARCHIVE -> ResourceActionType.ARCHIVE;
      case CREATE -> ResourceActionType.CREATE;
      case RENAME -> ResourceActionType.RENAME;
      case MOVE -> ResourceActionType.MOVE;
      case DELETE -> ResourceActionType.DELETE;
    };
  }
}
