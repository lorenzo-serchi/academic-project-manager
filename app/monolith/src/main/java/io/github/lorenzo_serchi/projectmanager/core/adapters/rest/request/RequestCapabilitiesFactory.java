/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.out.RequestCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestDto;

@ApplicationScoped
public class RequestCapabilitiesFactory {

  private final RequestAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  RequestCapabilitiesFactory(
      @Nonnull RequestAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull RequestCapabilitiesDto constructRequestCapabilities(@Nonnull RequestDto request) {
    final RequestCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities();
    final RequestCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(request.domainCapabilities());
    return new RequestCapabilitiesDto(
        cm.toDto(authzCapabilities.canAccept(), domainCapabilities.canAccept()),
        cm.toDto(authzCapabilities.canDeny(), domainCapabilities.canDeny()));
  }
}
