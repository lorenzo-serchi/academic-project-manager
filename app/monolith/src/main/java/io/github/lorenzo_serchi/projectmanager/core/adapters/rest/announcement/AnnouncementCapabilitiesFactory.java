/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.out.AnnouncementCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementDto;

@ApplicationScoped
public class AnnouncementCapabilitiesFactory {

  private final AnnouncementAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  AnnouncementCapabilitiesFactory(
      @Nonnull AnnouncementAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull AnnouncementCapabilitiesDto constructAnnouncementCapabilities(
      @Nonnull AnnouncementDto announcement) {
    final AnnouncementCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(announcement);
    final AnnouncementCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(announcement.domainCapabilities());
    return new AnnouncementCapabilitiesDto(
        cm.toDto(authzCapabilities.canChangeTitle(), domainCapabilities.canChangeTitle()),
        cm.toDto(authzCapabilities.canChangeMessage(), domainCapabilities.canChangeMessage()),
        cm.toDto(authzCapabilities.canTombstone(), domainCapabilities.canTombstone()));
  }
}
