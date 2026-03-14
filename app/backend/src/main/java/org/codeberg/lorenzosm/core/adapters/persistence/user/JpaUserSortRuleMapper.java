/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.user;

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
import org.codeberg.lorenzosm.core.application.dto.user.in.UserCursor;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSortRule;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSortRule.UserSortField;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.User_;

@Dependent
public class JpaUserSortRuleMapper extends JpaBaseSortRuleMapper<User, UserCursor> {

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<User> fieldSortRule, @Nonnull Root<User> user) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof UserSortField userSortField) {
      return switch (userSortField) {
        case LAST_NAME -> user.get(User_.lastName);
        case CREATED_AT -> user.get(User_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<User> sortRule,
      @Nonnull Root<User> user,
      @Nonnull UserCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof UserSortRule(UserSortField sortField, SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case LAST_NAME ->
            JpaSortRule.of(user.get(User_.lastName), cursor.getLastName(), sortDirection, cb);
        case CREATED_AT ->
            JpaSortRule.of(user.get(User_.createdAt), cursor.getCreatedAt(), sortDirection, cb);
      };
    } else {
      return null;
    }
  }
}
