/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.space;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.adapters.persistence.order.JpaSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceCursor;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSortRule;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSortRule.SpaceSortField;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName_;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;

@Dependent
public class JpaSpaceSortRuleMapper extends JpaBaseSortRuleMapper<Space, SpaceCursor> {

  private final JpaUtils jpaUtils;

  @Inject
  public JpaSpaceSortRuleMapper(@Nonnull JpaUtils jpaUtils) {
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<Space> fieldSortRule, @Nonnull Root<Space> space) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof SpaceSortField spaceSortField) {
      return switch (spaceSortField) {
        case NAME -> space.get(Space_.name);
        case CREATED_AT -> space.get(Space_.createdAt);
        case MEMBERS_COUNT -> space.get(Space_.membersCount);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nonnull Expression<?> mapRelevance(
      @Nonnull TextSearchRelevanceSortRule<Space> textSearchRelevanceSortRule,
      @Nonnull Root<Space> space,
      @Nonnull CriteriaBuilder cb) {
    return jpaUtils.getTextSearchQueryRelevance(
        space.get(Space_.searchVector), textSearchRelevanceSortRule.textSearchQuery(), cb);
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<Space> sortRule,
      @Nonnull Root<Space> space,
      @Nonnull SpaceCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof SpaceSortRule(SpaceSortField sortField, SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case NAME ->
            JpaSortRule.of(
                space.get(Space_.name).get(SpaceName_.nameText),
                cursor.getName(),
                sortDirection,
                cb);
        case CREATED_AT ->
            JpaSortRule.of(space.get(Space_.createdAt), cursor.getCreatedAt(), sortDirection, cb);
        case MEMBERS_COUNT ->
            JpaSortRule.of(
                space.get(Space_.membersCount), cursor.getMembersCount(), sortDirection, cb);
      };
    } else if (sortRule
        instanceof SortRule.TextSearchRelevanceSortRule<Space> searchRelevanceSortRule) {
      return JpaSortRule.of(
          jpaUtils.getTextSearchQueryRelevance(
              space.get(Space_.searchVector), cursor.getTextSearchQueryOrBlank(), cb),
          cursor.getRelevance(),
          searchRelevanceSortRule.sortDirection(),
          cb);
    } else {
      return null;
    }
  }
}
