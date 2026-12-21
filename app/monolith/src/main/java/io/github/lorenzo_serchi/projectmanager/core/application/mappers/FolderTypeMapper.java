/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.FolderTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.FolderType;

@ApplicationScoped
public class FolderTypeMapper {

  @Nonnull
  FolderTypeDto toDto(@Nonnull FolderType folderType) {
    return switch (folderType) {
      case ROOT -> FolderTypeDto.ROOT;
      case HOME -> FolderTypeDto.HOME;
      case TRASH -> FolderTypeDto.TRASH;
      case ARCHIVE -> FolderTypeDto.ARCHIVE;
      case USER_CREATED -> FolderTypeDto.USER_CREATED;
    };
  }

  @Nonnull
  FolderType toDomain(@Nonnull FolderTypeDto folderTypeDto) {
    return switch (folderTypeDto) {
      case ROOT -> FolderType.ROOT;
      case HOME -> FolderType.HOME;
      case TRASH -> FolderType.TRASH;
      case ARCHIVE -> FolderType.ARCHIVE;
      case USER_CREATED -> FolderType.USER_CREATED;
    };
  }
}
