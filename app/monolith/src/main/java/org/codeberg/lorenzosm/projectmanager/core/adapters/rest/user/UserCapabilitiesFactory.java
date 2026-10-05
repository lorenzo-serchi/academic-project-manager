/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.user;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.AuthzCapability;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.user.dto.out.UserCapabilitiesDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.out.UserCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.out.UserDto;

@ApplicationScoped
public class UserCapabilitiesFactory {

  private final UserAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  UserCapabilitiesFactory(
      @Nonnull UserAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull UserCapabilitiesDto constructUserCapabilities(@Nonnull UserDto user) {
    final UserCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(user);
    final UserCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(user.domainCapabilities());
    return new UserCapabilitiesDto(
        cm.toDto(authzCapabilities.canChangeSummary(), domainCapabilities.canChangeSummary()),
        cm.toDto(authzCapabilities.canChangeAbout(), domainCapabilities.canChangeAbout()),
        cm.toDto(
            authzCapabilities.canChangeProfilePicture(),
            domainCapabilities.canChangeProfilePicture()),
        cm.toDto(
            authzCapabilities.canChangeContactEmail(), domainCapabilities.canChangeContactEmail()),
        cm.toDto(
            authzCapabilities.canChangeContactPhoneNumber(),
            domainCapabilities.canChangeContactPhoneNumber()));
  }
}
