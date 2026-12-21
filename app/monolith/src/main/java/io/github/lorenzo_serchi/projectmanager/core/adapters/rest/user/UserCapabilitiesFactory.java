/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.out.UserCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;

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
