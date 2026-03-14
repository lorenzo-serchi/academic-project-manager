/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.request;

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
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestCursor;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSortRule;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSortRule.RequestSortField;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.Request_;

@Dependent
public class JpaRequestSortRuleMapper extends JpaBaseSortRuleMapper<Request, RequestCursor> {

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<Request> fieldSortRule, @Nonnull Root<Request> request) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof RequestSortField requestSortField) {
      return switch (requestSortField) {
        case CREATED_AT -> request.get(Request_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<Request> sortRule,
      @Nonnull Root<Request> request,
      @Nonnull RequestCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof
        RequestSortRule(RequestSortField sortField, SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case CREATED_AT ->
            JpaSortRule.of(request.get(Request_.createdAt), cursor.getCreatedAt(), sortDirection, cb);
      };
    } else {
      return null;
    }
  }
}
