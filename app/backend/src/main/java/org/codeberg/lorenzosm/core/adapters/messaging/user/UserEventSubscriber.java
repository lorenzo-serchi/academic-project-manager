/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.user;

import static org.codeberg.lorenzosm.common.adapters.messaging.Aggregates.USER;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Produces;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventHandlers;
import org.codeberg.lorenzosm.core.adapters.messaging.user.dto.UserCreatedIntegrationEvent;
import org.codeberg.lorenzosm.core.adapters.messaging.user.dto.UserDeletedIntegrationEvent;
import org.codeberg.lorenzosm.core.adapters.messaging.user.dto.UserUpdatedIntegrationEvent;
import org.codeberg.lorenzosm.core.application.dto.user.in.SynchronizeUserReadModelCommand;
import org.codeberg.lorenzosm.core.application.services.user.UserService;

class UserEventSubscriber {

  private final UserService userService;
  private final KeycloakMapper keycloakMapper;

  @Inject
  UserEventSubscriber(
      @Nonnull UserService userService,
      @Nonnull KeycloakMapper keycloakMapper) {
    this.userService = userService;
    this.keycloakMapper = keycloakMapper;
  }

  @Produces
  @ApplicationScoped
  DomainEventHandlers eventHandlers() {
    return DomainEventHandlers.newBuilder()
        .forAggregateType(USER)
        .withSubscriberId("UserDomainEventSubscriber")
        .onEvent(UserCreatedIntegrationEvent.class, this::syncUserReadModel)
        .onEvent(UserUpdatedIntegrationEvent.class, this::syncUserReadModel)
        .onEvent(UserDeletedIntegrationEvent.class, this::deleteUser)
        .build();
  }

  void syncUserReadModel(@Nonnull UserCreatedIntegrationEvent userCreatedEvent) {
    final SynchronizeUserReadModelCommand syncCommand =
        keycloakMapper.toSyncCommand(userCreatedEvent.payload());
    userService.syncUserReadModel(syncCommand);
  }

  void syncUserReadModel(@Nonnull UserUpdatedIntegrationEvent userUpdatedEvent) {
    final SynchronizeUserReadModelCommand syncCommand =
        keycloakMapper.toSyncCommand(userUpdatedEvent.payload());
    userService.syncUserReadModel(syncCommand);
  }

  private void deleteUser(@Nonnull UserDeletedIntegrationEvent event) {
    // TODO: need to figure out how to handle (potentially soft) deletion of everything the
    // user did in the app.
//    throw new UnsupportedOperationException();
  }
}
