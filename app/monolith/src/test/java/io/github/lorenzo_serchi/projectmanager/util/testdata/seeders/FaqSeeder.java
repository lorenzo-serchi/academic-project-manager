/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.FaqGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.FaqModel;

@ApplicationScoped
@Transactional
public class FaqSeeder {

  private final FaqGenerator faqGenerator;
  private final SpaceSeeder spaceSeeder;
  private final LabelSeeder labelSeeder;

  @Inject
  FaqSeeder(
      @Nonnull FaqGenerator faqGenerator,
      @Nonnull SpaceSeeder spaceSeeder,
      @Nonnull LabelSeeder labelSeeder) {
    this.faqGenerator = faqGenerator;
    this.spaceSeeder = spaceSeeder;
    this.labelSeeder = labelSeeder;
  }

  public @Nonnull Faq createPopulatedFaq() {
    final Space space = spaceSeeder.createSpace();
    return doCreatePopulatedFaq(space, FaqModel.ofDefault());
  }

  public @Nonnull Faq createFaq() {
    final Space space = spaceSeeder.createSpace();
    return faqGenerator.generateFaq(space, emptySet(), FaqModel.ofDefault());
  }

  public @Nonnull Faq createFaq(@Nonnull Set<Label> availableLabels) {
    final Space space = spaceSeeder.createSpace();
    return faqGenerator.generateFaq(space, availableLabels, FaqModel.ofDefault());
  }

  public @Nonnull Faq createFaq(@Nonnull FaqModel faqModel) {
    final Space space = spaceSeeder.createSpace();
    return faqGenerator.generateFaq(space, emptySet(), faqModel);
  }

  public @Nonnull Faq createFaq(@Nonnull Space space) {
    return faqGenerator.generateFaq(space, emptySet(), FaqModel.ofDefault());
  }

  public @Nonnull Faq createFaq(@Nonnull Space space, @Nonnull Set<Label> availableLabels) {
    return faqGenerator.generateFaq(space, availableLabels, FaqModel.ofDefault());
  }

  public @Nonnull Set<Faq> createFaqs() {
    final Space space = spaceSeeder.createSpace();
    return faqGenerator.generateFaqs(space, emptySet(), FaqModel.ofDefault());
  }

  public @Nonnull Set<Faq> createFaqs(@Nonnull FaqModel faqModel) {
    final Space space = spaceSeeder.createSpace();
    return faqGenerator.generateFaqs(space, emptySet(), faqModel);
  }

  public @Nonnull Set<Faq> createFaqs(@Nonnull Space space) {
    return faqGenerator.generateFaqs(space, emptySet(), FaqModel.ofDefault());
  }

  public @Nonnull Set<Faq> createFaqs(
      @Nonnull Space space, @Nonnull Set<Label> availableLabels, int count) {
    return faqGenerator.generateFaqs(space, availableLabels, FaqModel.ofDefault(), count);
  }

  public @Nonnull Set<Faq> createFaqs(@Nonnull Space space, @Nonnull Set<Label> availableLabels) {
    return faqGenerator.generateFaqs(space, availableLabels, FaqModel.ofDefault());
  }

  private @Nonnull Faq doCreatePopulatedFaq(@Nonnull Space space, @Nonnull FaqModel faqModel) {
    final Set<Label> labels = labelSeeder.createLabels(space);
    return faqGenerator.generateFaq(space, labels, faqModel);
  }
}
