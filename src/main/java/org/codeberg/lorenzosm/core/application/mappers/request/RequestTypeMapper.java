/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.RequestTypeDto;
import org.codeberg.lorenzosm.core.domain.model.request.RequestType;

@Dependent
public class RequestTypeMapper {

  public @Nonnull RequestType toDomain(@Nonnull RequestTypeDto dto) {
    return switch (dto) {
      case ASSIGNMENT_PROGRESS_REVIEW -> RequestType.ASSIGNMENT_PROGRESS_REVIEW;
      case TEAM_JOIN -> RequestType.TEAM_JOIN;
      case TASK_ASSIGNMENT -> RequestType.TASK_ASSIGNMENT;
      case TEAM_VERIFICATION -> RequestType.TEAM_VERIFICATION;
    };
  }
}
