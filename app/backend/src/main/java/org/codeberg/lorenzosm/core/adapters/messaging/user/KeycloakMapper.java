/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.user;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthRolesConfig;
import org.codeberg.lorenzosm.core.adapters.messaging.user.dto.UserEventDto.KeycloakUserDto;
import org.codeberg.lorenzosm.core.application.dto.user.in.SynchronizeUserReadModelCommand;
import org.codeberg.lorenzosm.core.domain.model.user.Role;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class KeycloakMapper {

  private static final Map<String, Role> KC_REALM_ROLES_MAP =
      Map.ofEntries(
          Map.entry(AuthRolesConfig.STUDENT, Role.STUDENT),
          Map.entry(AuthRolesConfig.PROFESSOR, Role.PROFESSOR),
          Map.entry(AuthRolesConfig.ADMIN, Role.ADMIN));

  public @Nonnull SynchronizeUserReadModelCommand toSyncCommand(@Nonnull KeycloakUserDto kcUser) {
    return SynchronizeUserReadModelCommand.newBuilder()
        .userId(UserId.of(kcUser.id()))
        .firstName(kcUser.firstName())
        .lastName(kcUser.lastName())
        .email(kcUser.email())
        .emailVerified(kcUser.emailVerified())
        .username(kcUser.username())
        .enabled(kcUser.enabled())
        .roles(toDomain(kcUser.realmRoles()))
        .createdAt(kcUser.createdAt())
        .build();
  }

  /** Maps Keycloak realm roles to the domain model equivalent, ignoring when no match exists. */
  private @Nonnull Set<Role> toDomain(@Nonnull Set<String> kcRoles) {
    return kcRoles.stream()
        .map(KC_REALM_ROLES_MAP::get)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());
  }
}
