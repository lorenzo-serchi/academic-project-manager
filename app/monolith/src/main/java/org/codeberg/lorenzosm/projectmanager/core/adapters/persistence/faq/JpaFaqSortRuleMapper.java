/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.faq;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaSortRule;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaContext;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query.FaqCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query.FaqSortRule;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqQuestion_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq_;

@Dependent
public class JpaFaqSortRuleMapper extends JpaAbstractSortRuleMapper<Faq, FaqCursor> {

  @Inject
  public JpaFaqSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, Faq> faq,
      @Nonnull FaqCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    if (sortRule instanceof FaqSortRule fieldSortRule) {
      return switch (fieldSortRule.sortField()) {
        case QUESTION ->
            JpaSortRule.of(
                faq.get(Faq_.question).get(FaqQuestion_.questionText),
                cursor.getQuestion(),
                fieldSortRule,
                cb);
        case CREATED_AT ->
            JpaSortRule.of(faq.get(Faq_.createdAt), cursor.getCreatedAt(), fieldSortRule, cb);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, Faq> faq, @Nonnull FaqCursor cursor, @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(faq.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
