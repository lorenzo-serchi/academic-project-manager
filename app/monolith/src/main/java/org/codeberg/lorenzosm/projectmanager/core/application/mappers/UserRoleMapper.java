/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.out.RoleDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserRole;

@ApplicationScoped
public class UserRoleMapper {

  private @Nonnull RoleDto toDto(@Nonnull UserRole userRole) {
    return doToDto(userRole);
  }

  public @Nonnull Set<RoleDto> toDto(@Nonnull Set<UserRole> userRoles) {
    return userRoles.stream().map(this::doToDto).collect(Collectors.toSet());
  }

  public @Nonnull Set<UserRole> toDomain(@Nonnull Set<RoleDto> roleDtos) {
    return roleDtos.stream().map(this::doToDomain).collect(Collectors.toSet());
  }

  public @Nonnull UserRole toDomain(@Nonnull RoleDto roleDto) {
    return doToDomain(roleDto);
  }

  private @Nonnull RoleDto doToDto(@Nonnull UserRole userRole) {
    return switch (userRole) {
      case ADMIN -> RoleDto.ADMIN;
      case PROFESSOR -> RoleDto.PROFESSOR;
      case STUDENT -> RoleDto.STUDENT;
    };
  }

  private @Nonnull UserRole doToDomain(@Nonnull RoleDto roleDto) {
    return switch (roleDto) {
      case ADMIN -> UserRole.ADMIN;
      case PROFESSOR -> UserRole.PROFESSOR;
      case STUDENT -> UserRole.STUDENT;
    };
  }
}
