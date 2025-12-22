/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.security;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.ws.rs.WebApplicationException;
import org.codeberg.lorenzosm.common.application.IdpService;
import org.codeberg.lorenzosm.core.application.dto.user.in.DeleteUserCommand;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// TODO: since this relies an a realmName configured in the application's properties, it would
//  be wise to make it an @ApplicationScoped bean created at startup.
@Dependent
public class KeycloakIdpService implements IdpService {

  private static final Logger log = LoggerFactory.getLogger(KeycloakIdpService.class);
  private final Keycloak keycloak;
  private final String realmName;

  // FIXME: [portability] the name of the config property references a Quarkus-specific one.
  public KeycloakIdpService(
      @Nonnull Keycloak keycloak,
      @ConfigProperty(name = "quarkus.keycloak.admin-client.realm") String realmName) {
    this.keycloak = keycloak;
    this.realmName = realmName;
  }

  // TODO: this just disables the user. Keycloak will need to be configured to eventually delete
  // disabled users.
  @Override
  public boolean deleteUser(@Nonnull DeleteUserCommand command) {
    final String userId = command.userId().asString();
    try {
      final UsersResource kcUsers =
          keycloak
              .realm(realmName)
              .users();
      final UserRepresentation kcUser = kcUsers.get(userId).toRepresentation();
      kcUser.setEnabled(false);
      kcUsers.get(userId).update(kcUser);
    } catch (WebApplicationException kcException) {
      if (kcException.getResponse().getStatus() == 404) {
        throw new UserNotFoundException(userId);
      } else {
        log.error("Error occurred when disabling Keycloak user.", kcException);
        return false;
      }
    }
    return true;
  }
}
