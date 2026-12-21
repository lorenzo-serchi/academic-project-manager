/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.out.TeamCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamDto;

@ApplicationScoped
public class TeamCapabilitiesFactory {

  private final TeamAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  TeamCapabilitiesFactory(
      @Nonnull TeamAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull TeamCapabilitiesDto constructTeamCapabilities(@Nonnull TeamDto team) {
    final TeamCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(team);
    final TeamCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(team.domainCapabilities());
    return new TeamCapabilitiesDto(
        cm.toDto(authzCapabilities.canJoin(), domainCapabilities.canJoin()),
        cm.toDto(authzCapabilities.canLeave(), domainCapabilities.canLeave()),
        cm.toDto(authzCapabilities.canShow(), domainCapabilities.canShow()),
        cm.toDto(authzCapabilities.canHide(), domainCapabilities.canHide()),
        cm.toDto(authzCapabilities.canVerify(), domainCapabilities.canVerify()),
        cm.toDto(
            authzCapabilities.canRequestVerification(),
            domainCapabilities.canRequestVerification()),
        cm.toDto(authzCapabilities.canAssign(), domainCapabilities.canAssign()),
        cm.toDto(authzCapabilities.canTombstone(), domainCapabilities.canTombstone()));
  }
}
