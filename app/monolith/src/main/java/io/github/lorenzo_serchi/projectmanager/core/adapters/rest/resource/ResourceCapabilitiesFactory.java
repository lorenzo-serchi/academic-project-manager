/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.out.ResourceCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;

@ApplicationScoped
public class ResourceCapabilitiesFactory {

  private final ResourceAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  ResourceCapabilitiesFactory(
      @Nonnull ResourceAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull ResourceCapabilitiesDto constructResourceCapabilities(
      @Nonnull ResourceIdExt resourceId,
      @Nonnull ResourceCapabilities<DomainCapability> domainCapabilities) {
    return toDto(authzService.getAuthzCapabilities(resourceId), domainCapabilities);
  }

  public @Nonnull ResourceCapabilitiesDto constructResourceCapabilities(
      @Nonnull ResourceDto resource) {
    return toDto(
        authzService.getAuthzCapabilities(resource),
        Objects.requireNonNull(resource.domainCapabilities()));
  }

  private @Nonnull ResourceCapabilitiesDto toDto(
      @Nonnull ResourceCapabilities<AuthzCapability> authzCapabilities,
      @Nonnull ResourceCapabilities<DomainCapability> domainCapabilities) {
    return new ResourceCapabilitiesDto(
        cm.toDto(authzCapabilities.canComment(), domainCapabilities.canComment()),
        cm.toDto(authzCapabilities.canAddChildren(), domainCapabilities.canAddChildren()),
        cm.toDto(authzCapabilities.canMove(), domainCapabilities.canMove()),
        cm.toDto(authzCapabilities.canArchive(), domainCapabilities.canArchive()),
        cm.toDto(authzCapabilities.canMoveToTrash(), domainCapabilities.canMoveToTrash()),
        cm.toDto(authzCapabilities.canRename(), domainCapabilities.canRename()),
        cm.toDto(authzCapabilities.canAddLabels(), domainCapabilities.canAddLabels()),
        cm.toDto(authzCapabilities.canRemoveLabels(), domainCapabilities.canRemoveLabels()));
  }
}
