/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.FaqEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.FaqDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.FaqModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.BinomialPointProcess;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.TimeDistribution;

@ApplicationScoped
public class FaqGenerator {

  // parameters
  private static final int FAQS_PER_SPACE_AVG = 10;
  private static final Duration FAQ_CREATION_DURATION = Duration.of(365, ChronoUnit.DAYS);

  // distributions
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
  private static final Function<Space, BinomialPointProcess> FAQ_CREATION_PROCESS =
      space ->
          BinomialPointProcess.fromAverage(
              Space.MAX_FAQS,
              FAQS_PER_SPACE_AVG,
              TimeRange.of(space.getCreatedAt(), FAQ_CREATION_DURATION));

  private final FaqDomainService faqDomainService;
  private final FaqEventPublisher faqEventPublisher;

  @Inject
  FaqGenerator(
      @Nonnull FaqDomainService faqDomainService, @Nonnull FaqEventPublisher faqEventPublisher) {
    this.faqDomainService = faqDomainService;
    this.faqEventPublisher = faqEventPublisher;
  }

  public @Nonnull FaqCreationCommand.Builder generateFaqCreationCommand(
      @Nonnull Space space, @Nonnull FaqModel faqModel, @Nonnull Set<Label> availableLabels) {
    final ModelGenerator<FaqModel> modelGenerator = ModelGenerator.fromModel(faqModel);
    return FaqCreationCommand.newBuilder()
        .space(space.getSpaceId())
        .question(modelGenerator.generateField(FaqModel::question))
        .answer(modelGenerator.generateField(FaqModel::answer))
        .drafted(modelGenerator.generateField(FaqModel::drafted))
        .labelIds(
            ASSIGNED_LABELS.apply(availableLabels).stream()
                .map(Label::getLabelId)
                .collect(Collectors.toSet()));
  }

  public @Nonnull Faq generateFaq(
      @Nonnull Space space, @Nonnull Set<Label> availableLabels, @Nonnull FaqModel faqModel) {
    return doGenerateFaq(
        space,
        availableLabels,
        faqModel,
        InstantUtils.randomBetween(TimeRange.of(space.getCreatedAt(), FAQ_CREATION_DURATION)));
  }

  public @Nonnull Set<Faq> generateFaqs(
      @Nonnull Space space,
      @Nonnull Set<Label> availableLabels,
      @Nonnull FaqModel faqModel,
      int count) {
    return TimeDistribution.ofUniform(FAQ_CREATION_DURATION)
        .sampleInstants(space.getCreatedAt(), count)
        .map(createdAt -> doGenerateFaq(space, availableLabels, faqModel, createdAt))
        .collect(Collectors.toSet());
  }

  public @Nonnull Set<Faq> generateFaqs(
      @Nonnull Space space, @Nonnull Set<Label> availableLabels, @Nonnull FaqModel faqModel) {
    return FAQ_CREATION_PROCESS
        .apply(space)
        .mapInstants(createdAt -> doGenerateFaq(space, availableLabels, faqModel, createdAt))
        .collect(Collectors.toSet());
  }

  private @Nonnull Faq doGenerateFaq(
      @Nonnull Space space,
      @Nonnull Set<Label> availableLabels,
      @Nonnull FaqModel faqModel,
      @Nonnull Instant createdAt) {
    final ModelGenerator<FaqModel> modelGenerator = ModelGenerator.fromModel(faqModel);
    final Faq faq =
        faqDomainService.createFaq(
            space,
            modelGenerator.generateField(FaqModel::question),
            modelGenerator.generateField(FaqModel::answer),
            modelGenerator.generateField(FaqModel::drafted),
            ASSIGNED_LABELS.apply(availableLabels),
            createdAt);
    faqEventPublisher.publish(faq.extractDomainEvents());
    return faq;
  }
}
