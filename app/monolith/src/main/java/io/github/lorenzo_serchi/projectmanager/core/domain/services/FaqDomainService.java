/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqAnswer;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;

@ApplicationScoped
public class FaqDomainService {

  // Domain Assertions

  /**
   * <strong>Performance note</strong>: {@code space} is expected to be loaded with its {@link
   * SpaceStatisticType#TOTAL_FAQS TOTAL_FAQS} statistic.
   */
  private static final DomainAssertion<Space> faqCreation =
      (space, runner) ->
          SpaceStatisticType.statisticIncrease.runWith(
              space, SpaceStatisticType.TOTAL_FAQS, runner);

  private final SpaceStatisticRepository spaceStatisticRepository;
  private final FaqRepository faqRepository;

  @Inject
  public FaqDomainService(
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull FaqRepository faqRepository) {
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.faqRepository = faqRepository;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded with its {@link SpaceStatisticType#TOTAL_FAQS
   *       TOTAL_FAQS} statistic.
   *   <li>{@code labels} are expected to be loaded with their {@code space}.
   * </ul>
   */
  public @Nonnull Faq createFaq(
      @Nonnull Space space,
      @Nonnull FaqQuestion question,
      @Nonnull FaqAnswer answer,
      boolean drafted,
      @Nonnull Set<Label> labels,
      @Nonnull Instant now) {
    faqCreation.assertFor(space);
    final Faq faq =
        FaqFactory.newFaqBuilder(question, answer, space, now)
            .drafted(drafted)
            .labels(labels)
            .build();
    faqRepository.add(faq);
    spaceStatisticRepository.onFaqEvents(space, faq.getDomainEvents());
    return faq;
  }

  public void changeFaqQuestion(
      @Nonnull Faq faq, @Nonnull FaqQuestion question, @Nonnull Instant now) {
    faq.changeQuestion(question, now);
  }

  public void changeFaqAnswer(@Nonnull Faq faq, @Nonnull FaqAnswer answer, @Nonnull Instant now) {
    faq.changeAnswer(answer, now);
  }

  public void changeFaqDraftedStatus(@Nonnull Faq faq, boolean drafted, @Nonnull Instant now) {
    if (drafted) {
      faq.draft(now);
    } else {
      faq.unDraft(now);
    }
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>the {@code faq} is expected to be loaded with its {@code space}.
   *   <li>the {@code label} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public void addLabelToFaq(@Nonnull Faq faq, @Nonnull Label label, @Nonnull Instant now) {
    final FaqLabelAssignment faqLabelAssignment = faq.addLabel(label, now);
    faqRepository.addFaqLabelAssignment(faqLabelAssignment, Faq.MAX_LABELS);
  }

  public void removeLabelFromFaq(@Nonnull Faq faq, @Nonnull Label label, @Nonnull Instant now) {
    faq.removeLabel(label, now);
    faqRepository.removeFaqLabelAssignment(faq, label);
  }

  /**
   * <strong>Performance note</strong>: {@code faq} is expected to be loaded with its {@code space}.
   */
  public void tombstoneFaq(@Nonnull Faq faq, @Nonnull Instant now) {
    if (faq.tombstone(now)) {
      spaceStatisticRepository.onFaqEvents(faq.getSpace(), faq.getDomainEvents());
    }
  }

  /**
   * <strong>Performance note</strong>: {@code space} is expected to be loaded with its {@link
   * SpaceStatisticType#TOTAL_FAQS TOTAL_FAQS} statistic.
   */
  public @Nonnull DomainCapability canCreateFaq(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(faqCreation, space);
  }

  public @Nonnull DomainCapability canChangeFaqQuestion(@Nonnull Faq faq) {
    return DomainCapability.fromDomainAssertion(Faq.questionChange, faq);
  }

  public @Nonnull DomainCapability canChangeFaqAnswer(@Nonnull Faq faq) {
    return DomainCapability.fromDomainAssertion(Faq.answerChange, faq);
  }

  public @Nonnull DomainCapability canDraft(@Nonnull Faq faq) {
    return DomainCapability.fromDomainAssertion(Faq.drafting, faq);
  }

  public @Nonnull DomainCapability canUnDraft(@Nonnull Faq faq) {
    return DomainCapability.fromDomainAssertion(Faq.unDrafting, faq);
  }

  public @Nonnull DomainCapability canAddLabelsToFaq(@Nonnull Faq faq) {
    return DomainCapability.fromDomainAssertion(Faq.labelAddition, faq);
  }

  public @Nonnull DomainCapability canRemoveLabelsFromFaq(@Nonnull Faq faq) {
    return DomainCapability.fromDomainAssertion(Faq.labelRemoval, faq);
  }

  public @Nonnull DomainCapability canTombstoneFaq(@Nonnull Faq faq) {
    return DomainCapability.fromDomainAssertion(Faq.tombstoning, faq);
  }
}
