/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.faq;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.order.JpaSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqCursor;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSortRule;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqSortRule.FaqSortField;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqQuestion_;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq_;

@Dependent
public class JpaFaqSortRuleMapper extends JpaBaseSortRuleMapper<Faq, FaqCursor> {

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<Faq> fieldSortRule, @Nonnull Root<Faq> faq) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof FaqSortField faqSortField) {
      return switch (faqSortField) {
        case QUESTION -> faq.get(Faq_.question);
        case CREATED_AT -> faq.get(Faq_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<Faq> sortRule,
      @Nonnull Root<Faq> faq,
      @Nonnull FaqCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof FaqSortRule(FaqSortField sortField, SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case QUESTION ->
            JpaSortRule.of(
                faq.get(Faq_.question).get(FaqQuestion_.questionText),
                cursor.getQuestion(),
                sortDirection,
                cb);
        case CREATED_AT ->
            JpaSortRule.of(faq.get(Faq_.createdAt), cursor.getCreatedAt(), sortDirection, cb);
      };
    } else {
      return null;
    }
  }
}
