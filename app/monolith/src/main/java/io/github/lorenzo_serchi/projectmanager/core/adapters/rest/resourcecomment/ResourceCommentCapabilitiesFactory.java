/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.out.ResourceCommentCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.ResourceCommentCapabilities;

@ApplicationScoped
public class ResourceCommentCapabilitiesFactory {

  private final ResourceCommentAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  ResourceCommentCapabilitiesFactory(
      @Nonnull ResourceCommentAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull ResourceCommentCapabilitiesDto constructResourceCommentCapabilities(
      @Nonnull ResourceCommentDto resourceComment) {
    final ResourceCommentCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(resourceComment);
    final ResourceCommentCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(resourceComment.domainCapabilities());
    return new ResourceCommentCapabilitiesDto(
        cm.toDto(authzCapabilities.canChangeText(), domainCapabilities.canChangeText()),
        cm.toDto(authzCapabilities.canTombstone(), domainCapabilities.canTombstone()));
  }
}
