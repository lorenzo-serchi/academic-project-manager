/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.events.FaqEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.FaqDomainService;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.FaqModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.BinomialPointProcess;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.ModelGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
public class FaqGenerator {

  // parameters
  private static final int FAQS_PER_SPACE_AVG = 10;
  private static final Duration FAQ_CREATION_DURATION = Duration.of(365, ChronoUnit.DAYS);

  // distributions
  private static final Function<Set<Label>, Set<Label>> ASSIGNED_LABELS =
      availableLabels -> {
        final Faker faker = GenerationContext.ofDefault().faker();
        return availableLabels.stream()
            .filter(label -> faker.random().nextBoolean())
            .collect(Collectors.toSet());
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
  FaqGenerator(@Nonnull FaqDomainService faqDomainService, @Nonnull FaqEventPublisher faqEventPublisher) {
    this.faqDomainService = faqDomainService;
    this.faqEventPublisher = faqEventPublisher;
  }

  public @Nonnull Set<Faq> generateFaqs(
      @Nonnull Space space, @Nonnull Set<Label> availableLabels, @Nonnull FaqModel faqModel) {
    return FAQ_CREATION_PROCESS
        .apply(space)
        .mapInstants(createdAt -> generateFaq(space, availableLabels, faqModel, createdAt))
        .collect(Collectors.toSet());
  }

  private @Nonnull Faq generateFaq(
      @Nonnull Space space,
      @Nonnull Set<Label> availableLabels,
      @Nonnull FaqModel faqModel,
      @Nonnull Instant createdAt) {
    final ModelGenerator<FaqModel> modelGenerator = ModelGenerator.fromModel(faqModel);
    final Faq faq = faqDomainService.createFaq(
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
