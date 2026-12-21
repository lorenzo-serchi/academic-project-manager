/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.out.TopicCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicDto;

@ApplicationScoped
public class TopicCapabilitiesFactory {

  private final TopicAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  TopicCapabilitiesFactory(
      @Nonnull TopicAuthorizationService authzService, @Nonnull CapabilityMapper cm) {

    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull TopicCapabilitiesDto constructTopicCapabilities(@Nonnull TopicDto topic) {
    final TopicCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(topic);
    final TopicCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(topic.domainCapabilities());
    return new TopicCapabilitiesDto(
        cm.toDto(authzCapabilities.canPost(), domainCapabilities.canPost()),
        cm.toDto(authzCapabilities.canChangeTitle(), domainCapabilities.canChangeTitle()),
        cm.toDto(authzCapabilities.canChangeBody(), domainCapabilities.canChangeBody()),
        cm.toDto(authzCapabilities.canChangeUrgency(), domainCapabilities.canChangeUrgency()),
        cm.toDto(authzCapabilities.canLock(), domainCapabilities.canLock()),
        cm.toDto(authzCapabilities.canUnlock(), domainCapabilities.canUnlock()),
        cm.toDto(authzCapabilities.canAddLabels(), domainCapabilities.canAddLabels()),
        cm.toDto(authzCapabilities.canRemoveLabels(), domainCapabilities.canRemoveLabels()));
  }
}
