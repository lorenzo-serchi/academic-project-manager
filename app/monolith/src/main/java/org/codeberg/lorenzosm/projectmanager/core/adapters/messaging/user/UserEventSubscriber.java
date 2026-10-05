/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.user;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Produces;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.DomainEventHandlers;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.util.AggregateType;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.user.dto.UserCreatedIntegrationEvent;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.user.dto.UserDeletedIntegrationEvent;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.user.dto.UserUpdatedIntegrationEvent;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.command.UserReadModelSynchronizationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.services.UserService;

class UserEventSubscriber {

  private final UserService userService;
  private final KeycloakMapper keycloakMapper;

  @Inject
  UserEventSubscriber(@Nonnull UserService userService, @Nonnull KeycloakMapper keycloakMapper) {
    this.userService = userService;
    this.keycloakMapper = keycloakMapper;
  }

  @Produces
  @ApplicationScoped
  DomainEventHandlers eventHandlers() {
    return DomainEventHandlers.newBuilder()
        .forAggregateType(AggregateType.USER)
        .withSubscriberId("UserDomainEventSubscriber")
        .onEvent(UserCreatedIntegrationEvent.class, this::syncUserReadModel)
        .onEvent(UserUpdatedIntegrationEvent.class, this::syncUserReadModel)
        .onEvent(UserDeletedIntegrationEvent.class, this::deleteUser)
        .build();
  }

  void syncUserReadModel(@Nonnull UserCreatedIntegrationEvent userCreatedEvent) {
    final UserReadModelSynchronizationCommand syncCommand =
        keycloakMapper.toSyncCommand(userCreatedEvent.payload());
    userService.syncUserReadModel(syncCommand);
  }

  void syncUserReadModel(@Nonnull UserUpdatedIntegrationEvent userUpdatedEvent) {
    final UserReadModelSynchronizationCommand syncCommand =
        keycloakMapper.toSyncCommand(userUpdatedEvent.payload());
    userService.syncUserReadModel(syncCommand);
  }

  private void deleteUser(@Nonnull UserDeletedIntegrationEvent event) {
    // TODO [deletion] need to tombstone everything the user created in the app
  }
}
