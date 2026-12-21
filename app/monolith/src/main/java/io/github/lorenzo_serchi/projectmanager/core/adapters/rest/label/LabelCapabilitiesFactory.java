/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.out.LabelCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;

@ApplicationScoped
public class LabelCapabilitiesFactory {

  private final LabelAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  LabelCapabilitiesFactory(
      @Nonnull LabelAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull LabelCapabilitiesDto constructLabelCapabilities(
      @Nonnull LabelIdExt labelId,
      @Nonnull LabelCapabilities<DomainCapability> domainCapabilities) {
    return toDto(authzService.getAuthzCapabilities(labelId), domainCapabilities);
  }

  public @Nonnull LabelCapabilitiesDto constructLabelCapabilities(@Nonnull LabelDto label) {
    return toDto(
        authzService.getAuthzCapabilities(label),
        Objects.requireNonNull(label.domainCapabilities()));
  }

  private @Nonnull LabelCapabilitiesDto toDto(
      @Nonnull LabelCapabilities<AuthzCapability> authzCapabilities,
      @Nonnull LabelCapabilities<DomainCapability> domainCapabilities) {
    return new LabelCapabilitiesDto(
        cm.toDto(authzCapabilities.canChangeName(), domainCapabilities.canChangeName()),
        cm.toDto(
            authzCapabilities.canChangeDescription(), domainCapabilities.canChangeDescription()),
        cm.toDto(authzCapabilities.canChangeColor(), domainCapabilities.canChangeColor()),
        cm.toDto(authzCapabilities.canAddChildren(), domainCapabilities.canAddChildren()),
        cm.toDto(authzCapabilities.canTombstone(), domainCapabilities.canTombstone()));
  }
}
