/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;

public final class FaqEventFactory extends DomainEventFactory {

  private FaqEventFactory() {
    // This utility class should not be instantiated
  }

  /**
   * <strong>Performance note</strong>: {@code faq} is expected to be loaded with its {@code space}.
   */
  public static @Nonnull FaqCreated faqCreated(@Nonnull Faq faq, @Nonnull Instant timestamp) {
    return new FaqCreated(
        randomId(),
        timestamp,
        faq.getFaqId(),
        faq.isDrafted(),
        faq.getSpace().getSpaceId(),
        faq.getSpace().getName());
  }

  public static @Nonnull FaqDraftedStatusChanged faqDraftedStatusChanged(
      @Nonnull Faq faq, @Nonnull Instant timestamp) {
    return new FaqDraftedStatusChanged(randomId(), timestamp, faq.getFaqId(), faq.isDrafted());
  }

  /**
   * <strong>Performance note</strong>: {@code faqLabelAssignment} is expected to be loaded with its
   * {@code faq} and {@code label}.
   */
  public static @Nonnull LabelAssignedToFaq labelAssigned(
      @Nonnull FaqLabelAssignment faqLabelAssignment, @Nonnull Instant timestamp) {
    return new LabelAssignedToFaq(
        randomId(),
        timestamp,
        faqLabelAssignment.getFaq().getFaqId(),
        faqLabelAssignment.getLabel().getLabelId());
  }

  public static @Nonnull LabelRemovedFromFaq labelRemoved(
      @Nonnull Faq faq, @Nonnull Label label, @Nonnull Instant timestamp) {
    return new LabelRemovedFromFaq(randomId(), timestamp, faq.getFaqId(), label.getLabelId());
  }

  public static @Nonnull FaqTombstoned faqTombstoned(@Nonnull Faq faq, @Nonnull Instant timestamp) {
    return new FaqTombstoned(randomId(), timestamp, faq.getFaqId(), faq.isDrafted());
  }
}
