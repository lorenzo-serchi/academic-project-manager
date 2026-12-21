/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceRoleDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;

@ApplicationScoped
public class SpaceRoleMapper {

  public SpaceRole toDomain(@Nonnull SpaceRoleDto dto) {
    return switch (dto) {
      case ORGANIZER -> SpaceRole.ORGANIZER;
      case ADVISOR -> SpaceRole.ADVISOR;
      case CANDIDATE -> SpaceRole.CANDIDATE;
    };
  }

  public SpaceRoleDto toDto(@Nonnull SpaceRole role) {
    return switch (role) {
      case ORGANIZER -> SpaceRoleDto.ORGANIZER;
      case ADVISOR -> SpaceRoleDto.ADVISOR;
      case CANDIDATE -> SpaceRoleDto.CANDIDATE;
    };
  }
}
