/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.space;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSortRule.SpaceSortField;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;

@Dependent
public class JpaSpaceSortRuleMapper extends JpaBaseSortRuleMapper<Space> {

  @Override
  protected @Nonnull Expression<?> getSortTarget(
      @Nonnull SingletonSortRule<Space> singletonSortRule,
      @Nonnull Root<Space> space) {
    final SortField sortField = singletonSortRule.sortField();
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
}
