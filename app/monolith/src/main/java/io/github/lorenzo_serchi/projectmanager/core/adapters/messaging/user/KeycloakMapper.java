/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.user;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthRolesConfig;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.user.dto.UserEventDto.KeycloakUserDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.command.UserReadModelSynchronizationCommand;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRole;

@Dependent
public class KeycloakMapper {

  private static final Map<String, UserRole> KC_REALM_ROLES_MAP =
      Map.ofEntries(
          Map.entry(AuthRolesConfig.STUDENT, UserRole.STUDENT),
          Map.entry(AuthRolesConfig.PROFESSOR, UserRole.PROFESSOR),
          Map.entry(AuthRolesConfig.ADMIN, UserRole.ADMIN));

  public @Nonnull UserReadModelSynchronizationCommand toSyncCommand(
      @Nonnull KeycloakUserDto kcUser) {
    return UserReadModelSynchronizationCommand.newBuilder()
        .userId(UserIdExt.of(kcUser.id()))
        .firstName(kcUser.firstName())
        .lastName(kcUser.lastName())
        .email(kcUser.email())
        .emailVerified(kcUser.emailVerified())
        .username(kcUser.username())
        .enabled(kcUser.enabled())
        .roles(doToDomain(kcUser.realmRoles()))
        .createdAt(kcUser.createdAt())
        .build();
  }

  public @Nonnull Set<UserRole> toDomain(@Nonnull Set<String> kcRoles) {
    return doToDomain(kcRoles);
  }

  /** Maps Keycloak realm roles to the domain model equivalent, ignoring when no match exists. */
  private @Nonnull Set<UserRole> doToDomain(@Nonnull Set<String> kcRoles) {
    return kcRoles.stream()
        .map(KC_REALM_ROLES_MAP::get)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());
  }
}
