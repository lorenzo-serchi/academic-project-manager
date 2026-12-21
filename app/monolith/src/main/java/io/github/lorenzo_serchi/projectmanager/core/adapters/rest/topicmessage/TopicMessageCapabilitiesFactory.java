/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.out.TopicMessageCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessageCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto;

@ApplicationScoped
public class TopicMessageCapabilitiesFactory {

  private final TopicMessageAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  TopicMessageCapabilitiesFactory(
      @Nonnull TopicMessageAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull TopicMessageCapabilitiesDto constructTopicMessageCapabilities(
      @Nonnull TopicMessageDto message) {
    final TopicMessageCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(message);
    final TopicMessageCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(message.domainCapabilities());
    return new TopicMessageCapabilitiesDto(
        cm.toDto(authzCapabilities.canReply(), domainCapabilities.canReply()),
        cm.toDto(authzCapabilities.canChangeText(), domainCapabilities.canChangeText()),
        cm.toDto(authzCapabilities.canTombstone(), domainCapabilities.canTombstone()));
  }
}
