/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.security;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.ws.rs.WebApplicationException;
import io.github.lorenzo_serchi.projectmanager.common.application.IdpService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// TODO [maintainability] since this relies an a realmName configured in the application's
//  properties, it would be wise to make it an @ApplicationScoped bean created at startup (in
//  order to catch errors early)
@Dependent
public class KeycloakIdpService implements IdpService {

  private static final Logger log = LoggerFactory.getLogger(KeycloakIdpService.class);
  private final Keycloak keycloak;
  private final String realmName;

  // FIXME [portability] the name of the config property references a Quarkus-specific one
  public KeycloakIdpService(
      @Nonnull Keycloak keycloak,
      @ConfigProperty(name = "quarkus.keycloak.admin-client.realm") String realmName) {
    this.keycloak = keycloak;
    this.realmName = realmName;
  }

  // TODO [deletion] this just disables the user. Keycloak will need to be configured to eventually
  //  delete disabled users.
  @Override
  public boolean tombstoneUser(@Nonnull UserIdExt userId) {
    final String userIdString = userId.toString();
    try {
      final UsersResource kcUsers = keycloak.realm(realmName).users();
      final UserRepresentation kcUser = kcUsers.get(userIdString).toRepresentation();
      kcUser.setEnabled(false);
      kcUsers.get(userIdString).update(kcUser);
    } catch (WebApplicationException kcException) {
      if (kcException.getResponse().getStatus() == 404) {
        throw UserException.ofNotFound(userIdString);
      } else {
        log.error("Error occurred when disabling Keycloak user.", kcException);
        return false;
      }
    }
    return true;
  }
}
