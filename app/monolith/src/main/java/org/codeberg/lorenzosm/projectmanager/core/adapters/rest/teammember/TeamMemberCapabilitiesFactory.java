/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.teammember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.AuthzCapability;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.teammember.dto.out.TeamMemberCapabilitiesDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.out.TeamMemberCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.out.TeamMemberDto;

@ApplicationScoped
public class TeamMemberCapabilitiesFactory {

  private final TeamMemberAuthorizationService authzService;
  private final CapabilityMapper cm;

  TeamMemberCapabilitiesFactory(
      @Nonnull TeamMemberAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull TeamMemberCapabilitiesDto constructTeamMemberCapabilities(
      @Nonnull TeamMemberDto teamMember) {
    final TeamMemberCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(teamMember);
    final TeamMemberCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(teamMember.domainCapabilities());
    return new TeamMemberCapabilitiesDto(
        cm.toDto(
            authzCapabilities.canGivePublishingConsent(),
            domainCapabilities.canGivePublishingConsent()),
        cm.toDto(
            authzCapabilities.canWithholdPublishingConsent(),
            domainCapabilities.canWithholdPublishingConsent()));
  }
}
