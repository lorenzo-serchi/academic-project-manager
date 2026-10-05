/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.out.TeamStatusDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamStatus;

@ApplicationScoped
public class TeamStatusMapper {

  public @Nonnull TeamStatusDto toAppDto(@Nonnull TeamStatus status) {
    return switch (status) {
      case UNVERIFIED -> TeamStatusDto.UNVERIFIED;
      case VERIFIED -> TeamStatusDto.VERIFIED;
      case ACTIVE -> TeamStatusDto.ACTIVE;
      case RETIRED -> TeamStatusDto.RETIRED;
    };
  }

  public @Nonnull TeamStatus toDomain(@Nonnull TeamStatusDto dto) {
    return switch (dto) {
      case UNVERIFIED -> TeamStatus.UNVERIFIED;
      case VERIFIED -> TeamStatus.VERIFIED;
      case ACTIVE -> TeamStatus.ACTIVE;
      case RETIRED -> TeamStatus.RETIRED;
    };
  }
}
