/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentStatusDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentStatus;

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
