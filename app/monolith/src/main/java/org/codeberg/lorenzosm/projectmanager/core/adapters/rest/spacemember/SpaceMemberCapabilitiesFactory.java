/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.AuthzCapability;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.spacemember.dto.out.SpaceMemberCapabilitiesDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.out.SpaceMemberCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;

@ApplicationScoped
public class SpaceMemberCapabilitiesFactory {

  private final SpaceMemberAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  SpaceMemberCapabilitiesFactory(
      @Nonnull SpaceMemberAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull SpaceMemberCapabilitiesDto constructSpaceMemberCapabilities(
      @Nonnull SpaceMemberDto spaceMember) {
    final SpaceMemberCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(spaceMember);
    final SpaceMemberCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(spaceMember.domainCapabilities());
    return new SpaceMemberCapabilitiesDto(
        cm.toDto(authzCapabilities.canChangeAbout(), domainCapabilities.canChangeAbout()),
        cm.toDto(
            authzCapabilities.canChangeActiveAdvisoriesLimit(),
            domainCapabilities.canChangeActiveAdvisoriesLimit()),
        cm.toDto(authzCapabilities.canAdvise(), domainCapabilities.canAdvise()));
  }
}
