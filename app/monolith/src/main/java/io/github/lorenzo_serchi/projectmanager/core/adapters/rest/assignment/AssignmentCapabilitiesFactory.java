/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.out.AssignmentCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentDto;

@ApplicationScoped
public class AssignmentCapabilitiesFactory {

  private final AssignmentAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  AssignmentCapabilitiesFactory(
      @Nonnull AssignmentAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  /** <strong>Performance note</strong>: 0-2 queries are performed */
  public @Nonnull AssignmentCapabilitiesDto constructAssignmentCapabilities(
      @Nonnull AssignmentDto assignment) {
    final AssignmentCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(assignment);
    final AssignmentCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(assignment.domainCapabilities());
    return new AssignmentCapabilitiesDto(
        cm.toDto(
            authzCapabilities.canCreateProgressReview(),
            domainCapabilities.canCreateProgressReview()),
        cm.toDto(authzCapabilities.canCreateTopic(), domainCapabilities.canCreateTopic()),
        cm.toDto(authzCapabilities.canChangeProgress(), domainCapabilities.canChangeProgress()),
        cm.toDto(authzCapabilities.canChangeScore(), domainCapabilities.canChangeScore()),
        cm.toDto(authzCapabilities.canPublish(), domainCapabilities.canPublish()),
        cm.toDto(authzCapabilities.canUnpublish(), domainCapabilities.canUnpublish()),
        cm.toDto(authzCapabilities.canAddAdvisors(), domainCapabilities.canAddAdvisors()),
        cm.toDto(authzCapabilities.canRemoveAdvisors(), domainCapabilities.canRemoveAdvisors()),
        cm.toDto(authzCapabilities.canTombstone(), domainCapabilities.canTombstone()));
  }
}
