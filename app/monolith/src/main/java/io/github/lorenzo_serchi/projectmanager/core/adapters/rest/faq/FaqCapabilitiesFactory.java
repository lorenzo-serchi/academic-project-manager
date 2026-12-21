/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.out.FaqCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqDto;

@ApplicationScoped
public class FaqCapabilitiesFactory {

  private final FaqAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  FaqCapabilitiesFactory(
      @Nonnull FaqAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull FaqCapabilitiesDto constructFaqCapabilities(@Nonnull FaqDto faq) {
    final FaqCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(faq);
    final FaqCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(faq.domainCapabilities());
    return new FaqCapabilitiesDto(
        cm.toDto(authzCapabilities.canChangeQuestion(), domainCapabilities.canChangeQuestion()),
        cm.toDto(authzCapabilities.canChangeAnswer(), domainCapabilities.canChangeAnswer()),
        cm.toDto(authzCapabilities.canDraft(), domainCapabilities.canDraft()),
        cm.toDto(authzCapabilities.canUnDraft(), domainCapabilities.canUnDraft()),
        cm.toDto(authzCapabilities.canAddLabels(), domainCapabilities.canAddLabels()),
        cm.toDto(authzCapabilities.canRemoveLabels(), domainCapabilities.canRemoveLabels()),
        cm.toDto(authzCapabilities.canTombstone(), domainCapabilities.canTombstone()));
  }
}
