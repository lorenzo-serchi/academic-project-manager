/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import static java.util.Collections.emptySet;
import static java.util.stream.Collectors.toMap;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.ResourceGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.ResourceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
@Transactional
public class ResourceSeeder {

  private static final int DEFAULT_RESOURCES_COUNT = 3;
  private static final int DEFAULT_CHILDREN_COUNT = 3;

  private final TransactionUtils txUtils;
  private final ResourceGenerator resourceGenerator;
  private final AssignmentSeeder assignmentSeeder;
  private final AssignmentRepository assignmentRepository;

  @Inject
  public ResourceSeeder(
      @Nonnull TransactionUtils txUtils,
      @Nonnull ResourceGenerator resourceGenerator,
      @Nonnull AssignmentSeeder assignmentSeeder,
      @Nonnull AssignmentRepository assignmentRepository) {
    this.txUtils = txUtils;
    this.resourceGenerator = resourceGenerator;
    this.assignmentSeeder = assignmentSeeder;
    this.assignmentRepository = assignmentRepository;
  }

  public @Nonnull Resource createResource(@Nonnull Assignment assignment) {
    return resourceGenerator.generateResource(
        assignment,
        emptySet(),
        getAssignmentParticipants(assignment),
        emptySet(),
        ResourceModel.ofDefault());
  }

  public @Nonnull Resource createResource(
      @Nonnull Resource parentFolder, @Nonnull SpaceMember creator) {
    return resourceGenerator.generateResource(
        parentFolder.getAssignment(),
        Set.of(parentFolder),
        Set.of(creator),
        emptySet(),
        ResourceModel.ofDefault());
  }

  public @Nonnull Resource createResource(@Nonnull ResourceModel resourceModel) {
    final Assignment assignment =
        txUtils.runInNewTransaction(
            () -> assignmentSeeder.createAssignment(AssignmentModel.ofActive()));
    return resourceGenerator.generateResource(
        assignment, emptySet(), getAssignmentParticipants(assignment), emptySet(), resourceModel);
  }

  public @Nonnull Resource createResource(@Nonnull Resource parentFolder) {
    return resourceGenerator.generateResource(
        parentFolder.getAssignment(),
        Set.of(parentFolder),
        getAssignmentParticipants(parentFolder.getAssignment()),
        emptySet(),
        ResourceModel.ofDefault());
  }

  public @Nonnull Resource createResource(
      @Nonnull Assignment assignment, @Nonnull SpaceMember creator) {
    return resourceGenerator.generateResource(
        assignment, emptySet(), Set.of(creator), emptySet(), ResourceModel.ofDefault());
  }

  public @Nonnull Resource createResource(
      @Nonnull Assignment assignment,
      @Nonnull SpaceMember creator,
      @Nonnull ResourceModel resourceModel) {
    return resourceGenerator.generateResource(
        assignment, emptySet(), Set.of(creator), emptySet(), resourceModel);
  }

  public @Nonnull Resource createResource(
      @Nonnull Assignment assignment, @Nonnull ResourceModel resourceModel) {
    return resourceGenerator.generateResource(
        assignment, emptySet(), getAssignmentParticipants(assignment), emptySet(), resourceModel);
  }

  public @Nonnull Resource createResource(
      @Nonnull Resource parentFolder, @Nonnull ResourceModel resourceModel) {
    return resourceGenerator.generateResource(
        parentFolder.getAssignment(),
        Set.of(parentFolder),
        getAssignmentParticipants(parentFolder.getAssignment()),
        emptySet(),
        resourceModel);
  }

  public @Nonnull Resource createResource(
      @Nonnull Resource parentFolder,
      @Nonnull SpaceMember creator,
      @Nonnull ResourceModel resourceModel) {
    return resourceGenerator.generateResource(
        parentFolder.getAssignment(),
        Set.of(parentFolder),
        Set.of(creator),
        emptySet(),
        resourceModel);
  }

  public @Nonnull Set<Resource> createResources(@Nonnull Assignment assignment, int count) {
    return resourceGenerator.generateResources(
        assignment,
        getAssignmentParticipants(assignment),
        emptySet(),
        ResourceModel.ofDefault(),
        AppModel.getDefaultResourceCreationRange(),
        count);
  }

  public @Nonnull Set<Resource> createResources(
      @Nonnull Assignment assignment, @Nonnull SpaceMember creator) {
    return resourceGenerator.generateResources(
        assignment,
        Set.of(creator),
        emptySet(),
        ResourceModel.ofDefault(),
        AppModel.getDefaultResourceCreationRange(),
        DEFAULT_RESOURCES_COUNT);
  }

  public @Nonnull Set<Resource> createResources(@Nonnull Assignment assignment) {
    return resourceGenerator
        .generateResources(
            Map.ofEntries(Map.entry(assignment, getAssignmentParticipants(assignment))),
            emptySet(),
            ResourceModel.ofDefault())
        .get(assignment);
  }

  public @Nonnull Set<Resource> createResources(
      @Nonnull Assignment assignment, @Nonnull TimeRange timeRange) {
    final List<TimeRange> timeRanges = TimeRange.splitInto(timeRange, 2);
    return resourceGenerator.generateResources(
        assignment,
        getAssignmentParticipants(assignment),
        emptySet(),
        ResourceModel.ofDefault(),
        timeRanges.getLast(),
        DEFAULT_RESOURCES_COUNT);
  }

  public @Nonnull Set<Resource> createChildrenResources(@Nonnull Resource parentFolder) {
    final Assignment assignment = parentFolder.getAssignment();
    final Set<Resource> result = new HashSet<>();
    for (int i = 0; i < DEFAULT_CHILDREN_COUNT; i++) {
      result.add(
          resourceGenerator.generateResource(
              assignment,
              Set.of(parentFolder),
              getAssignmentParticipants(assignment),
              emptySet(),
              ResourceModel.ofDefault()));
    }
    return result;
  }

  public @Nonnull Set<Resource> createResources(@Nonnull ResourceModel resourceModel) {
    return doCreateResources(resourceModel);
  }

  public @Nonnull Set<Resource> createResources() {
    return doCreateResources(ResourceModel.ofDefault());
  }

  public @Nonnull Set<Resource> createResources(
      @Nonnull Assignment assignment, @Nonnull Set<Label> availableLabels) {
    return resourceGenerator
        .generateResources(
            Map.ofEntries(Map.entry(assignment, getAssignmentParticipants(assignment))),
            availableLabels,
            ResourceModel.ofFile())
        .get(assignment);
  }

  public @Nonnull Map<Assignment, Set<Resource>> createResources(
      @Nonnull Set<Assignment> assignments) {
    return resourceGenerator.generateResources(
        assignments.stream()
            .collect(toMap(assignment -> assignment, this::getAssignmentParticipants)),
        emptySet(),
        ResourceModel.ofDefault());
  }

  private @Nonnull Set<Resource> doCreateResources(@Nonnull ResourceModel resourceModel) {
    final Assignment assignment =
        txUtils.runInNewTransaction(
            () -> assignmentSeeder.createAssignment(AssignmentModel.ofActive()));
    return resourceGenerator
        .generateResources(
            Map.ofEntries(Map.entry(assignment, getAssignmentParticipants(assignment))),
            emptySet(),
            resourceModel)
        .get(assignment);
  }

  private @Nonnull Set<SpaceMember> getAssignmentParticipants(@Nonnull Assignment assignment) {
    return txUtils.runInNewTransaction(() ->
        assignmentRepository
            .loadById(assignment.getAssignmentId())
            .map(Assignment::getParticipants)
            .orElseThrow());
  }
}
