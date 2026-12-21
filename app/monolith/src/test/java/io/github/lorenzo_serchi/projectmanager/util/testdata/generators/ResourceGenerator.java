/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceAssignmentIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsHomeFolder;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceCreationParameters;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.events.ResourceEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.ResourceDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.ResourceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.BinomialPointProcess;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.TimeDistribution;

@ApplicationScoped
public class ResourceGenerator {

  // parameters
  private static final int MAX_RESOURCES = 20;
  private static final int RESOURCES_PER_ASSIGNMENT_AVG = 5;
  private static final Duration RESOURCE_CREATION_DURATION = Duration.of(365, ChronoUnit.DAYS);

  // distributions
  private static final Function<Assignment, BinomialPointProcess> RESOURCE_CREATION_PROCESS =
      assignment ->
          BinomialPointProcess.fromAverage(
              MAX_RESOURCES,
              RESOURCES_PER_ASSIGNMENT_AVG,
              TimeRange.of(assignment.getCreatedAt(), RESOURCE_CREATION_DURATION));
  private static final Function<Set<Resource>, Resource> PARENT_FOLDER =
      availableResources ->
          GenerationContext.ofDefault()
              .faker()
              .options()
              .option(
                  availableResources.stream()
                      .sorted(Comparator.comparing(Resource::getIdNonNull))
                      .toArray(Resource[]::new));
  private static final Function<Set<SpaceMember>, SpaceMember> CREATOR =
      availableCreators ->
          GenerationContext.ofDefault()
              .faker()
              .options()
              .option(
                  availableCreators.stream()
                      .sorted(Comparator.comparing(SpaceMember::getIdNonNull))
                      .toArray(SpaceMember[]::new));
  private static final Function<Set<Label>, Set<Label>> ASSIGNED_LABELS =
      availableLabels -> {
        final Faker faker = GenerationContext.ofDefault().faker();
        Set<Label> randomSet =
            availableLabels.stream()
                .filter(label -> faker.random().nextBoolean())
                .collect(Collectors.toSet());
        if (randomSet.isEmpty() && !availableLabels.isEmpty()) {
          randomSet =
              Set.of(
                  faker
                      .options()
                      .option(
                          availableLabels.stream()
                              .sorted(Comparator.comparing(Label::getIdNonNull))
                              .toArray(Label[]::new)));
        }
        return randomSet;
      };

  private final ResourceDomainService resourceDomainService;
  private final ResourceEventPublisher resourceEventPublisher;
  private final ResourceRepository resourceRepository;

  @Inject
  public ResourceGenerator(
      @Nonnull ResourceDomainService resourceDomainService,
      @Nonnull ResourceEventPublisher resourceEventPublisher,
      @Nonnull ResourceRepository resourceRepository) {
    this.resourceDomainService = resourceDomainService;
    this.resourceEventPublisher = resourceEventPublisher;
    this.resourceRepository = resourceRepository;
  }

  public @Nonnull ResourceCreationCommand.Builder generateResourceCreationCommand(
      @Nonnull Assignment assignment,
      @Nonnull Resource parentFolder,
      @Nonnull SpaceMember creator,
      @Nonnull Set<Label> availableLabels,
      @Nonnull ResourceModel resourceModel) {
    final ModelGenerator<ResourceModel> modelGenerator = ModelGenerator.fromModel(resourceModel);
    return ResourceCreationCommand.newBuilder()
        .assignmentId(assignment.getAssignmentId())
        .resourceParameters(
            new ResourceCreationParameters(
                parentFolder.getResourceId(),
                modelGenerator.generateField(ResourceModel::name),
                modelGenerator.generateNullableField(ResourceModel::data)))
        .creatorId(creator.getUserId())
        .labelIds(
            ASSIGNED_LABELS.apply(availableLabels).stream()
                .map(Label::getLabelId)
                .collect(Collectors.toSet()));
  }

  public @Nonnull ResourceCreationCommand.Builder generateResourceCreationCommand(
      @Nonnull Assignment assignment,
      @Nonnull Set<SpaceMember> availableCreators,
      @Nonnull Set<Resource> availableParentFolders,
      @Nonnull Set<Label> availableLabels,
      @Nonnull ResourceModel resourceModel) {
    final ModelGenerator<ResourceModel> modelGenerator = ModelGenerator.fromModel(resourceModel);
    final Resource parentFolder =
        PARENT_FOLDER.apply(
            availableParentFolders.isEmpty()
                ? Set.of(
                    resourceRepository
                        .loadBy(resourceAssignmentIs(assignment).and(resourceIsHomeFolder()))
                        .orElseThrow())
                : availableParentFolders);
    return ResourceCreationCommand.newBuilder()
        .assignmentId(assignment.getAssignmentId())
        .resourceParameters(
            new ResourceCreationParameters(
                parentFolder != null ? parentFolder.getResourceId() : null,
                modelGenerator.generateField(ResourceModel::name),
                modelGenerator.generateNullableField(ResourceModel::data)))
        .creatorId(CREATOR.apply(availableCreators).getUserId())
        .labelIds(
            ASSIGNED_LABELS.apply(availableLabels).stream()
                .map(Label::getLabelId)
                .collect(Collectors.toSet()));
  }

  public @Nonnull Resource generateResource(
      @Nonnull Assignment assignment,
      @Nonnull Set<Resource> candidateParentResources,
      @Nonnull Set<SpaceMember> availableCreators,
      @Nonnull Set<Label> availableLabels,
      @Nonnull ResourceModel resourceModel) {
    return doGenerateResource(
        assignment,
        candidateParentResources.isEmpty()
            ? Set.of(
                resourceRepository
                    .loadBy(resourceAssignmentIs(assignment).and(resourceIsHomeFolder()))
                    .orElseThrow())
            : candidateParentResources,
        availableCreators,
        availableLabels,
        resourceModel,
        InstantUtils.randomBetween(TimeRange.ofAfterOrAt(assignment.getCreatedAt())));
  }

  public @Nonnull Set<Resource> generateResources(
      @Nonnull Assignment assignment,
      @Nonnull Set<SpaceMember> availableCreators,
      @Nonnull Set<Label> availableLabels,
      @Nonnull ResourceModel resourceModel,
      @Nonnull TimeRange timeRange,
      int count) {
    final Set<Resource> resources = new HashSet<>();
    final Set<Resource> candidateParents =
        new HashSet<>(
            Set.of(
                resourceRepository
                    .loadBy(resourceAssignmentIs(assignment).and(resourceIsHomeFolder()))
                    .orElseThrow()));
    TimeDistribution.ofUniform(timeRange.getDuration())
        .sampleInstants(timeRange.start(), count)
        .forEach(createdAt -> {
          final Resource resource =
              doGenerateResource(
                  assignment,
                  candidateParents,
                  availableCreators,
                  availableLabels,
                  resourceModel,
                  createdAt);
          candidateParents.add(resource);
          resources.add(resource);
        });
    return resources;
  }

  public @Nonnull Map<Assignment, Set<Resource>> generateResources(
      @Nonnull Map<Assignment, Set<SpaceMember>> availableCreatorsByAssignment,
      @Nonnull Set<Label> availableLabels,
      @Nonnull ResourceModel resourceModel) {
    final Map<Assignment, Set<Resource>> resourcesByAssignment = new HashMap<>();
    for (Assignment assignment : availableCreatorsByAssignment.keySet()) {
      resourcesByAssignment.put(
          assignment,
          doGenerateResources(
              assignment,
              availableCreatorsByAssignment.get(assignment),
              availableLabels,
              resourceModel));
    }
    return resourcesByAssignment;
  }

  private @Nonnull Set<Resource> doGenerateResources(
      @Nonnull Assignment assignment,
      @Nonnull Set<SpaceMember> availableCreators,
      @Nonnull Set<Label> availableLabels,
      @Nonnull ResourceModel resourceModel) {
    final Set<Resource> resources = new HashSet<>();
    final Set<Resource> candidateParents =
        new HashSet<>(
            Set.of(
                resourceRepository
                    .loadBy(resourceAssignmentIs(assignment).and(resourceIsHomeFolder()))
                    .orElseThrow()));
    RESOURCE_CREATION_PROCESS
        .apply(assignment)
        .sampleInstants()
        .forEach(createdAt -> {
          final Resource resource =
              doGenerateResource(
                  assignment,
                  candidateParents,
                  availableCreators,
                  availableLabels,
                  resourceModel,
                  createdAt);
          candidateParents.add(resource);
          resources.add(resource);
        });
    return resources;
  }

  private @Nonnull Resource doGenerateResource(
      @Nonnull Assignment assignment,
      @Nonnull Set<Resource> candidateParentResources,
      @Nonnull Set<SpaceMember> availableCreators,
      @Nonnull Set<Label> availableLabels,
      @Nonnull ResourceModel resourceModel,
      @Nonnull Instant createdAt) {
    final ModelGenerator<ResourceModel> modelGenerator = ModelGenerator.fromModel(resourceModel);
    final SpaceMember creator = CREATOR.apply(availableCreators);
    final Set<Resource> availableParentFolders =
        candidateParentResources.stream()
            .filter(candidateParent ->
                resourceDomainService
                    .canCreateResource(assignment, candidateParent, creator)
                    .isGranted())
            .collect(Collectors.toSet());
    final Resource resource =
        resourceDomainService.createResource(
            assignment,
            PARENT_FOLDER.apply(availableParentFolders),
            modelGenerator.generateField(ResourceModel::name),
            modelGenerator.generateNullableField(ResourceModel::data),
            creator,
            ASSIGNED_LABELS.apply(availableLabels),
            createdAt);
    resourceEventPublisher.publish(resource.extractDomainEvents());
    return resource;
  }
}
