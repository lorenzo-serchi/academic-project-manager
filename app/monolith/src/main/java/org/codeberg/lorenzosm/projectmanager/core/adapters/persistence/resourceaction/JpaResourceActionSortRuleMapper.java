/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.resourceaction;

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
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionSortRule;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceAction;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceAction_;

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
