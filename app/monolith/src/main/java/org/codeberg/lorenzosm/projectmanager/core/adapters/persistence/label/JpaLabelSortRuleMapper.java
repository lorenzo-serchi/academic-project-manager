/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.label;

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
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.tree.AbstractTreeNode_;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.tree.DefaultTreeNodeName_;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query.LabelCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label_;

@Dependent
public class JpaLabelSortRuleMapper extends JpaAbstractSortRuleMapper<Label, LabelCursor> {

  @Inject
  public JpaLabelSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, Label> label,
      @Nonnull LabelCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    if (sortRule instanceof LabelSortRule labelSortRule) {
      return switch (labelSortRule.sortField()) {
        case DEPTH ->
            JpaSortRule.of(
                label.get(AbstractTreeNode_.depth), cursor.getDepth(), labelSortRule, cb);
        case NAME ->
            JpaSortRule.of(
                label.get(Label_.name).get(DefaultTreeNodeName_.nameText),
                cursor.getName(),
                labelSortRule,
                cb);
        case CREATED_AT ->
            JpaSortRule.of(label.get(Label_.createdAt), cursor.getCreatedAt(), labelSortRule, cb);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, Label> label, @Nonnull LabelCursor cursor, @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(label.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
