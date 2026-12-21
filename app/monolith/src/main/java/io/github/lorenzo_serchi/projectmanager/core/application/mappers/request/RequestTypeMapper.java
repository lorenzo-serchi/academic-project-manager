/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestType;

@ApplicationScoped
public class RequestTypeMapper {

  public @Nonnull RequestTypeDto toDto(@Nonnull RequestType type) {
    return switch (type) {
      case ASSIGNMENT_PROGRESS_REVIEW -> RequestTypeDto.ASSIGNMENT_PROGRESS_REVIEW;
      case TEAM_JOIN -> RequestTypeDto.TEAM_JOIN;
      case TASK_ASSIGNMENT -> RequestTypeDto.TASK_ASSIGNMENT;
      case TEAM_VERIFICATION -> RequestTypeDto.TEAM_VERIFICATION;
    };
  }

  public @Nonnull RequestType toDomain(@Nonnull RequestTypeDto dto) {
    return switch (dto) {
      case ASSIGNMENT_PROGRESS_REVIEW -> RequestType.ASSIGNMENT_PROGRESS_REVIEW;
      case TEAM_JOIN -> RequestType.TEAM_JOIN;
      case TASK_ASSIGNMENT -> RequestType.TASK_ASSIGNMENT;
      case TEAM_VERIFICATION -> RequestType.TEAM_VERIFICATION;
    };
  }
}
