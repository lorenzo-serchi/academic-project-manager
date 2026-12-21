/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import static java.util.Collections.emptySet;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.parentFolderIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceNameIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.TriDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceData;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class ResourceDomainService {

  private final ResourceRepository resourceRepository;
  private final AssignmentDomainService assignmentDomainService;

  @Inject
  public ResourceDomainService(
      @Nonnull ResourceRepository resourceRepository,
      @Nonnull AssignmentDomainService assignmentDomainService) {
    this.resourceRepository = resourceRepository;
    this.assignmentDomainService = assignmentDomainService;
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  public @Nonnull Set<Resource> initializeResourceTree(
      @Nonnull Assignment assignment, @Nonnull SpaceMember creator) {
    final Resource root =
        ResourceFactory.initializeRoot(assignment, creator, assignment.getCreatedAt());
    final Resource home =
        ResourceFactory.initializeHome(assignment, root, creator, assignment.getCreatedAt());
    final Resource trash =
        ResourceFactory.initializeTrash(assignment, root, creator, assignment.getCreatedAt());
    final Resource archive =
        ResourceFactory.initializeArchive(assignment, root, creator, assignment.getCreatedAt());
    final Set<Resource> resources = Set.of(root, home, trash, archive);
    resourceRepository.addAll(resources);
    return resources;
  }

  /**
   * <strong>Performance note</strong>: {@code parentFolder} is expected to be loaded with its
   * {@code space}.
   */
  public @Nonnull Resource createResource(
      @Nonnull Assignment assignment,
      @Nonnull Resource parentFolder,
      @Nonnull ResourceName name,
      @Nullable ResourceData data,
      @Nonnull SpaceMember creator,
      @Nonnull Set<Label> labels,
      @Nonnull Instant now) {
    getResourceCreationAssertion().assertFor(assignment, parentFolder, creator);
    final Resource resource =
        ResourceFactory.newResourceBuilder(parentFolder.getAssignment(), name, creator, now)
            .data(data)
            .parentFolder(parentFolder)
            .labels(labels)
            .build();
    resourceRepository.add(resource);
    return resource;
  }

  /**
   * <strong>Performance note</strong>: {@code resource} is expected to be loaded with its {@code
   * parentFolder}.
   */
  public void changeResourceName(
      @Nonnull Resource resource,
      @Nonnull Set<Resource> descendants,
      @Nonnull ResourceName name,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant now) {
    resource.changeName(name, descendants, actorUserId, now);
  }

  public void moveResource(
      @Nonnull Resource resource,
      @Nonnull Set<Resource> resourceDescendants,
      @Nullable Resource targetFolder,
      @Nullable Set<Resource> targetFolderAncestors,
      @Nullable ResourceName updatedName,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant now) {
    Resource.moveTo(
        resource,
        targetFolder,
        updatedName,
        actorUserId,
        resourceDescendants,
        targetFolderAncestors,
        now);
  }

  public void moveResourceToTrash(
      @Nonnull Resource resource,
      @Nonnull Set<Resource> resourceDescendants,
      @Nonnull Resource trash,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant now) {
    final ResourceName nameInTrash =
        resourceRepository.exists(resourceNameIs(resource.getName()).and(parentFolderIs(trash)))
            ? ResourceName.of(
                resource.getName() + "-" + UUID.randomUUID().toString().substring(0, 8))
            : resource.getName();
    Resource.moveTo(
        resource, trash, nameInTrash, actorUserId, resourceDescendants, emptySet(), now);
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>the {@code resource} is expected to be loaded with its {@code space}.
   *   <li>the {@code label} is expected to be loaded with its {@code space}
   * </ul>
   */
  public void addLabelToResource(
      @Nonnull Resource resource, @Nonnull Label label, @Nonnull Instant now) {
    final ResourceLabelAssignment resourceLabelAssignment = resource.addLabel(label, now);
    resourceRepository.addResourceLabelAssignment(resourceLabelAssignment, Resource.MAX_LABELS);
  }

  public void removeLabelFromResource(
      @Nonnull Resource resource, @Nonnull Label label, @Nonnull Instant now) {
    resource.removeLabel(label, now);
    resourceRepository.removeResourceLabelAssignment(resource, label);
  }

  /**
   * <strong>Performance note</strong>: the {@code assignment} is expected to be loaded with its
   * {@code space}.
   */
  public @Nonnull DomainCapability canCreateResource(
      @Nonnull Assignment assignment,
      @Nonnull Resource parentFolder,
      @Nullable SpaceMember creator) {
    if (creator == null) return DomainCapability.ofUnavailable();
    return DomainCapability.fromDomainAssertion(
            getResourceCreationAssertion(), assignment, parentFolder, creator)
        .and(parentFolder.canAddChild());
  }

  public @Nonnull DomainCapability canMoveResource(@Nonnull Resource resource) {
    return DomainCapability.fromDomainAssertion(Resource.moving, resource);
  }

  public @Nonnull DomainCapability canArchiveResource(@Nonnull Resource resource) {
    return DomainCapability.fromDomainAssertion(Resource.archiving, resource);
  }

  public @Nonnull DomainCapability canMoveResourceToTrash(@Nonnull Resource resource) {
    return DomainCapability.fromDomainAssertion(Resource.deleting, resource);
  }

  public @Nonnull DomainCapability canChangeResourceName(@Nonnull Resource resource) {
    return DomainCapability.fromDomainAssertion(Resource.nameChange, resource);
  }

  public @Nonnull DomainCapability canAddLabelsToResource(@Nonnull Resource resource) {
    return DomainCapability.fromDomainAssertion(Resource.labelAddition, resource);
  }

  public @Nonnull DomainCapability canRemoveLabelsFromResource(@Nonnull Resource resource) {
    return DomainCapability.fromDomainAssertion(Resource.labelRemoval, resource);
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  private @Nonnull TriDomainAssertion<Assignment, Resource, SpaceMember>
      getResourceCreationAssertion() {
    return (assignment, parentFolder, creator, runner) -> {
      if (assignment.isArchived()) {
        runner.addException(ResourceException::ofNotCreatableInArchivedAssignment);
      }
      // FIXME [bug] should only allow creation in folders that are descendants of the Home folder
      // (otherwise users can create in Trash/Archive folders too)
      if (!parentFolder.isHomeFolder() && !parentFolder.isUserCreatedFolder()) {
        runner.addException(ResourceException.ofNotCreatableInTargetFolder(parentFolder));
      }
      if (assignmentDomainService.isSpaceMemberNotParticipating(assignment, creator)) {
        runner.addException(ResourceException::ofCreatableOnlyByParticipants);
      }
    };
  }
}
