/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resourceaction;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaSortRule;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction_;

@Dependent
public class JpaResourceActionSortRuleMapper
    extends JpaAbstractSortRuleMapper<ResourceAction, ResourceActionCursor> {

  @Inject
  public JpaResourceActionSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, ResourceAction> resourceAction,
      @Nonnull ResourceActionCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    if (sortRule instanceof ResourceActionSortRule fieldSortRule) {
      return switch (fieldSortRule.sortField()) {
        case TIMESTAMP ->
            JpaSortRule.of(
                resourceAction.get(ResourceAction_.timestamp),
                cursor.getTimestamp(),
                fieldSortRule,
                cb);
      };

    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, ResourceAction> resourceAction,
      @Nonnull ResourceActionCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(resourceAction.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
