/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.LabelDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.LabelModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.BinomialPointProcess;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.TimeDistribution;

@ApplicationScoped
public class LabelGenerator {

  // parameters
  private static final double PARENTING_PROBABILITY = 0.5;
  private static final int LABELS_PER_SPACE_AVG = 10;
  private static final Duration LABEL_CREATION_DURATION = Duration.of(365, ChronoUnit.DAYS);

  // distributions
  private static final Function<Set<Label>, Label> PARENT_LABEL =
      availableLabels -> {
        final GenerationContext ctx = GenerationContext.ofDefault();
        return !availableLabels.isEmpty() && ctx.rng().nextDouble() <= PARENTING_PROBABILITY
            ? ctx.faker()
                .options()
                .option(
                    availableLabels.stream()
                        .sorted(Comparator.comparing(Label::getIdNonNull))
                        .toArray(Label[]::new))
            : null;
      };
  private static final Function<Space, BinomialPointProcess> LABEL_CREATION_PROCESS =
      space ->
          BinomialPointProcess.fromAverage(
              Space.MAX_LABELS,
              LABELS_PER_SPACE_AVG,
              TimeRange.of(space.getCreatedAt(), LABEL_CREATION_DURATION));

  private final EntityManager em;
  private final LabelDomainService labelDomainService;
  private final LabelEventPublisher labelEventPublisher;

  @Inject
  LabelGenerator(
      @Nonnull EntityManager em,
      @Nonnull LabelDomainService labelDomainService,
      @Nonnull LabelEventPublisher labelEventPublisher) {
    this.em = em;
    this.labelDomainService = labelDomainService;
    this.labelEventPublisher = labelEventPublisher;
  }

  public @Nonnull LabelCreationCommand.Builder generateLabelCreationCommand(
      @Nonnull Space space, @Nonnull LabelModel labelModel) {
    final ModelGenerator<LabelModel> modelGenerator = ModelGenerator.fromModel(labelModel);
    return LabelCreationCommand.newBuilder()
        .spaceId(space.getSpaceId())
        .name(modelGenerator.generateField(LabelModel::name))
        .description(modelGenerator.generateField(LabelModel::description))
        .color(modelGenerator.generateField(LabelModel::color));
  }

  public @Nonnull Label generateLabel(
      @Nonnull Space space, @Nonnull Label parentLabel, @Nonnull LabelModel labelModel) {
    final ModelGenerator<LabelModel> modelGenerator = ModelGenerator.fromModel(labelModel);
    final Label label =
        labelDomainService.createLabel(
            space,
            modelGenerator.generateField(LabelModel::name),
            modelGenerator.generateField(LabelModel::description),
            modelGenerator.generateField(LabelModel::color),
            parentLabel,
            InstantUtils.randomBetween(
                TimeRange.of(space.getCreatedAt(), LABEL_CREATION_DURATION)));
    labelEventPublisher.publish(label.extractDomainEvents());
    return label;
  }

  public @Nonnull Label generateLabel(
      @Nonnull Space space,
      @Nonnull Set<Label> availableParentLabels,
      @Nonnull LabelModel labelModel) {
    return doGenerateLabel(
        space,
        availableParentLabels,
        labelModel,
        InstantUtils.randomBetween(TimeRange.of(space.getCreatedAt(), LABEL_CREATION_DURATION)));
  }

  public @Nonnull Set<Label> generateLabels(
      @Nonnull Space space, @Nonnull LabelModel labelModel, int count) {
    final Set<Label> labels = new HashSet<>();
    TimeDistribution.ofUniform(LABEL_CREATION_DURATION)
        .sampleInstants(space.getCreatedAt(), count)
        .forEach(createdAt -> labels.add(doGenerateLabel(space, labels, labelModel, createdAt)));
    return labels;
  }

  public @Nonnull Set<Label> generateLabels(@Nonnull Space space, @Nonnull LabelModel labelModel) {
    final Set<Label> labels = new HashSet<>();
    LABEL_CREATION_PROCESS
        .apply(space)
        .sampleInstants()
        .forEach(createdAt -> labels.add(doGenerateLabel(space, labels, labelModel, createdAt)));
    return labels;
  }

  private @Nonnull Label doGenerateLabel(
      @Nonnull Space space,
      @Nonnull Set<Label> availableParentLabels,
      @Nonnull LabelModel labelModel,
      @Nonnull Instant createdAt) {
    final ModelGenerator<LabelModel> modelGenerator = ModelGenerator.fromModel(labelModel);
    final Label parentLabel = PARENT_LABEL.apply(availableParentLabels);
    if (parentLabel != null) {
      em.flush();
    }
    final Label label =
        labelDomainService.createLabel(
            space,
            modelGenerator.generateField(LabelModel::name),
            modelGenerator.generateField(LabelModel::description),
            modelGenerator.generateField(LabelModel::color),
            parentLabel,
            createdAt);
    labelEventPublisher.publish(label.extractDomainEvents());
    return label;
  }
}
