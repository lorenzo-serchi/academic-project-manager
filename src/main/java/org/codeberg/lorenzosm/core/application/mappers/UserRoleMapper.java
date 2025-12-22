/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.core.application.dto.user.out.RoleDto;
import org.codeberg.lorenzosm.core.domain.model.user.Role;

/** Implementation note: this is a Fragile Base Class. */
@Dependent
public class UserRoleMapper {

  public @Nonnull Set<RoleDto> toDto(@Nonnull Set<Role> roles) {
    return roles.stream().map(this::toDto).collect(Collectors.toSet());
  }

  /** Implementation note: avoid overriding this method, as {@link #toDto(Set)} depends on it. */
  public @Nonnull RoleDto toDto(@Nonnull Role role) {
    return switch (role) {
      case ADMIN -> RoleDto.ADMIN;
      case PROFESSOR -> RoleDto.PROFESSOR;
      case STUDENT -> RoleDto.STUDENT;
    };
  }

  public @Nonnull Set<Role> toDomain(@Nonnull Set<RoleDto> roleDtos) {
    return roleDtos.stream().map(this::toDomain).collect(Collectors.toSet());
  }

  /** Implementation note: avoid overriding this method, as {@link #toDomain(Set)} depends on it. */
  public @Nonnull Role toDomain(@Nonnull RoleDto roleDto) {
    return switch (roleDto) {
      case ADMIN -> Role.ADMIN;
      case PROFESSOR -> Role.PROFESSOR;
      case STUDENT -> Role.STUDENT;
    };
  }
}
