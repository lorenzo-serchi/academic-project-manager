/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSortRule.RequestSortField;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.Request_;

@Dependent
public class JpaRequestSortRuleMapper extends JpaBaseSortRuleMapper<Request> {

  @Override
  protected @Nonnull Expression<?> getSortTarget(
      @Nonnull SingletonSortRule<Request> singletonSortRule, @Nonnull Root<Request> request) {
    final SortField sortField = singletonSortRule.sortField();
    if (sortField instanceof RequestSortField requestSortField) {
      return switch (requestSortField) {
        case CREATED_AT -> request.get(Request_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }
}
