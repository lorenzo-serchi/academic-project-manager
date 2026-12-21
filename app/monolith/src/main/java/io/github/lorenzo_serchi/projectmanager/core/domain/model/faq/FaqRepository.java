/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq.FaqLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;

public interface FaqRepository extends Repository<Faq, FaqIdExt, FaqLoadableField> {

  /**
   * Adds the {@code faqLabelAssignment} and updates the FAQ's {@code labelsCount}.
   *
   * @throws FaqException if {@code labelsCount} would exceed {@code labelsLimit}.
   */
  void addFaqLabelAssignment(@Nonnull FaqLabelAssignment faqLabelAssignment, int labelsLimit);

  /**
   * Removes the {@code FaqLabelAssignment} identified by {@code faq} and {@code label}, and updates
   * the faq's {@code labelsCount}.
   */
  void removeFaqLabelAssignment(@Nonnull Faq faq, @Nonnull Label label);
}
