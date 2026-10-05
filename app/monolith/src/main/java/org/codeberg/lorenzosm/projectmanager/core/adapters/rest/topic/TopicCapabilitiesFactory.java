/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topic;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.AuthzCapability;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topic.dto.out.TopicCapabilitiesDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.out.TopicCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.out.TopicDto;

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
