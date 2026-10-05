/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.task.out.TaskStatusDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskStatus;

@ApplicationScoped
public class TaskStatusMapper {

  public @Nonnull TaskStatusDto toAppDto(@Nonnull TaskStatus status) {
    return switch (status) {
      case DRAFTED -> TaskStatusDto.DRAFTED;
      case AVAILABLE -> TaskStatusDto.UNASSIGNED;
      case ASSIGNED -> TaskStatusDto.ASSIGNED;
    };
  }

  public @Nonnull TaskStatus toDomain(@Nonnull TaskStatusDto dto) {
    return switch (dto) {
      case DRAFTED -> TaskStatus.DRAFTED;
      case UNASSIGNED -> TaskStatus.AVAILABLE;
      case ASSIGNED -> TaskStatus.ASSIGNED;
    };
  }
}
