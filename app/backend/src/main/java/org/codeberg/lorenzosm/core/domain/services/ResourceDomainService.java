/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentException;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceFactory;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

@Dependent
public class ResourceDomainService {

  private final AssignmentRepository assignmentRepository;

  @Inject
  public ResourceDomainService(@Nonnull AssignmentRepository assignmentRepository) {
    this.assignmentRepository = assignmentRepository;
  }

  public @Nonnull Resource createResource(
      @Nonnull Assignment assignment,
      @Nullable Resource parentFolder,
      @Nonnull ResourceName name,
      @Nullable ResourceData data,
      @Nonnull SpaceMember creator) {
    final var resourceBuilder = ResourceFactory.initializeResource(assignment, name, creator);

    if (assignment.hasEnded()) {
      throw AssignmentException.ofEndedAssignmentUnmodifiable();
    }
    if (data != null) {
      resourceBuilder.data(data);
    }
    final Resource resource = resourceBuilder.build();
    if (parentFolder != null) {
      if (!parentFolder.getAssignment().equals(assignment)) {
        throw ResourceException.ofParentResourceAssignmentDiffers();
      }
      parentFolder.addResource(resource);
    }
    if (!assignmentRepository.isAssignedCandidate(
        assignment.getAssignmentId(), creator.getUserId())) {
      throw ResourceException.ofCreatorMustBeAssignedCandidate();
    }

    return resource;
  }
}
