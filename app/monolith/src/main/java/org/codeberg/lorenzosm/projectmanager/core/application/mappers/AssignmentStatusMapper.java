/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.out.AssignmentStatusDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentStatus;

@ApplicationScoped
public class AssignmentStatusMapper {

  public @Nonnull AssignmentStatus toDomain(@Nonnull AssignmentStatusDto dto) {
    return switch (dto) {
      case ACTIVE -> AssignmentStatus.ACTIVE;
      case ARCHIVED -> AssignmentStatus.ARCHIVED;
      case PUBLISHED -> AssignmentStatus.PUBLISHED;
    };
  }

  public @Nonnull AssignmentStatusDto toAppDto(@Nonnull AssignmentStatus status) {
    return switch (status) {
      case ACTIVE -> AssignmentStatusDto.ACTIVE;
      case ARCHIVED -> AssignmentStatusDto.ARCHIVED;
      case PUBLISHED -> AssignmentStatusDto.PUBLISHED;
    };
  }
}
