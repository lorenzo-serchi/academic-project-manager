/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceRoleDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.JoinSpaceRequestRoleDto;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;

@Dependent
public class SpaceRoleMapper {

  public SpaceRole toDomain(@Nonnull SpaceRoleDto dto) {
    return switch (dto) {
      case ORGANIZER -> SpaceRole.ORGANIZER;
      case ADVISOR -> SpaceRole.ADVISOR;
      case CANDIDATE -> SpaceRole.CANDIDATE;
    };
  }

  public SpaceRole toDomain(@Nonnull JoinSpaceRequestRoleDto dto) {
    return switch (dto) {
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
