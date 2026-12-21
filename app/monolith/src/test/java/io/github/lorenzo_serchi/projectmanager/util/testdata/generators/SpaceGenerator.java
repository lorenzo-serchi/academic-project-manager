/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.events.SpaceEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.SpaceDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.HomogeneousPoissonTimeProcess;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.TimeDistribution;

@ApplicationScoped
public class SpaceGenerator {

  // parameters
  private static final int SPACES_PER_PROFESSOR_AVG = 7;

  // distributions
  private static final Function<TimeRange, HomogeneousPoissonTimeProcess> SPACE_CREATION_PROCESS =
      timeRange -> HomogeneousPoissonTimeProcess.of(SPACES_PER_PROFESSOR_AVG, timeRange);

  private final SpaceDomainService spaceDomainService;
  private final SpaceEventPublisher spaceEventPublisher;

  @Inject
  SpaceGenerator(
      @Nonnull SpaceDomainService spaceDomainService,
      @Nonnull SpaceEventPublisher spaceEventPublisher) {
    this.spaceDomainService = spaceDomainService;
    this.spaceEventPublisher = spaceEventPublisher;
  }

  public @Nonnull SpaceCreationCommand.Builder generateSpaceCreationCommand(
      @Nonnull User professor, @Nonnull SpaceModel spaceModel) {
    final ModelGenerator<SpaceModel> modelGenerator = ModelGenerator.fromModel(spaceModel);
    return SpaceCreationCommand.newBuilder()
        .name(modelGenerator.generateField(SpaceModel::name))
        .description(modelGenerator.generateField(SpaceModel::description))
        .locked(modelGenerator.generateField(SpaceModel::locked))
        .discoverable(modelGenerator.generateField(SpaceModel::discoverable))
        .candidatePassword(modelGenerator.generateField(SpaceModel::candidatePassword))
        .advisorPassword(modelGenerator.generateField(SpaceModel::advisorPassword))
        .creatorId(professor.getUserId());
  }

  public @Nonnull Set<Space> generateSpaces(
      @Nonnull User professor, @Nonnull SpaceModel spaceModel, int count) {
    return TimeDistribution.ofUniform(AppModel.getDefaultSpaceCreationRange().getDuration())
        .sampleInstants(AppModel.getDefaultSpaceCreationRange().start(), count)
        .map(createdAt -> doGenerateSpace(professor, spaceModel, createdAt))
        .collect(Collectors.toSet());
  }

  public @Nonnull Set<Space> generateSpaces(
      @Nonnull User professor, @Nonnull SpaceModel spaceModel) {
    return doGenerateSpaces(professor, spaceModel, AppModel.getDefaultSpaceCreationRange());
  }

  public @Nonnull Set<Space> generateSpaces(
      @Nonnull User professor, @Nonnull SpaceModel spaceModel, @Nonnull TimeRange timeRange) {
    return doGenerateSpaces(professor, spaceModel, timeRange);
  }

  public @Nonnull Space generateSpace(@Nonnull User professor, @Nonnull SpaceModel spaceModel) {
    return doGenerateSpace(
        professor,
        spaceModel,
        TimeDistribution.ofUniform(AppModel.getDefaultSpaceCreationRange().getDuration())
            .sampleInstant(AppModel.getDefaultSpaceCreationRange().start()));
  }

  public @Nonnull Space generateSpace(
      @Nonnull User professor, @Nonnull SpaceModel spaceModel, @Nonnull TimeRange timeRange) {
    return doGenerateSpace(professor, spaceModel, timeRange);
  }

  private @Nonnull Space doGenerateSpace(
      @Nonnull User professor, @Nonnull SpaceModel spaceModel, @Nonnull TimeRange timeRange) {
    return doGenerateSpace(
        professor,
        spaceModel,
        TimeDistribution.ofUniform(timeRange.getDuration()).sampleInstant(timeRange.start()));
  }

  private @Nonnull Set<Space> doGenerateSpaces(
      @Nonnull User professor, @Nonnull SpaceModel spaceModel, @Nonnull TimeRange timeRange) {
    return SPACE_CREATION_PROCESS
        .apply(timeRange)
        .mapInstants(createdAt -> doGenerateSpace(professor, spaceModel, createdAt))
        .collect(Collectors.toSet());
  }

  private @Nonnull Space doGenerateSpace(
      @Nonnull User professor, @Nonnull SpaceModel spaceModel, @Nonnull Instant createdAt) {
    final ModelGenerator<SpaceModel> modelGenerator = ModelGenerator.fromModel(spaceModel);
    final Space space =
        spaceDomainService.createSpace(
            modelGenerator.generateField(SpaceModel::name),
            modelGenerator.generateField(SpaceModel::candidatePassword),
            modelGenerator.generateField(SpaceModel::advisorPassword),
            modelGenerator.generateField(SpaceModel::description),
            modelGenerator.generateField(SpaceModel::locked),
            modelGenerator.generateField(SpaceModel::discoverable),
            modelGenerator.generateField(SpaceModel::preferences),
            professor,
            createdAt);
    spaceEventPublisher.publish(space.extractDomainEvents());
    return space;
  }
}
