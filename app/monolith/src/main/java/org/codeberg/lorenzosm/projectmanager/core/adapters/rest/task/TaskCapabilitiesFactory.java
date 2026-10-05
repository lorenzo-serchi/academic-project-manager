/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.task;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.AuthzCapability;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.CapabilityMapper;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.task.dto.out.TaskCapabilitiesDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.task.out.TaskCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.task.out.TaskDto;

@ApplicationScoped
public class TaskCapabilitiesFactory {

  private final TaskAuthorizationService authzService;
  private final CapabilityMapper cm;

  @Inject
  TaskCapabilitiesFactory(
      @Nonnull TaskAuthorizationService authzService, @Nonnull CapabilityMapper cm) {
    this.authzService = authzService;
    this.cm = cm;
  }

  public @Nonnull TaskCapabilitiesDto constructTaskCapabilities(@Nonnull TaskDto task) {
    final TaskCapabilities<AuthzCapability> authzCapabilities =
        authzService.getAuthzCapabilities(task);
    final TaskCapabilities<DomainCapability> domainCapabilities =
        Objects.requireNonNull(task.domainCapabilities());
    return new TaskCapabilitiesDto(
        cm.toDto(authzCapabilities.canChangeTitle(), domainCapabilities.canChangeTitle()),
        cm.toDto(authzCapabilities.canChangeStatement(), domainCapabilities.canChangeStatement()),
        cm.toDto(authzCapabilities.canDraft(), domainCapabilities.canDraft()),
        cm.toDto(authzCapabilities.canUnDraft(), domainCapabilities.canUnDraft()),
        cm.toDto(authzCapabilities.canRequest(), domainCapabilities.canRequest()),
        cm.toDto(authzCapabilities.canAddLabels(), domainCapabilities.canAddLabels()),
        cm.toDto(authzCapabilities.canRemoveLabels(), domainCapabilities.canRemoveLabels()),
        cm.toDto(authzCapabilities.canTombstone(), domainCapabilities.canTombstone()),
        cm.toDto(authzCapabilities.canAssign(), domainCapabilities.canAssign()));
  }
}
