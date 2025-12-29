/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.faq.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;

public record FaqSortRule(
    @Nonnull FaqSortField sortField,
    @Nonnull SortDirection sortDirection
) implements SingletonSortRule<Faq> {

  public enum FaqSortField implements SortField {
    QUESTION,
    CREATED_AT,
  }
}
