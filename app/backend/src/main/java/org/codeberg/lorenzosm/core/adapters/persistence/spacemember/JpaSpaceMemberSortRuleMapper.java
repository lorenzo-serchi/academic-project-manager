/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.spacemember;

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
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberCursor;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSortRule;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSortRule.SpaceMemberSortField;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.core.domain.model.user.User_;

@Dependent
public class JpaSpaceMemberSortRuleMapper
    extends JpaBaseSortRuleMapper<SpaceMember, SpaceMemberCursor> {

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<SpaceMember> fieldSortRule, @Nonnull Root<SpaceMember> spaceMember) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof SpaceMemberSortField spaceMemberSortField) {
      return switch (spaceMemberSortField) {
        // FIXME: [performance] denormalize
        case LAST_NAME -> spaceMember.join(SpaceMember_.user).get(User_.lastName);
        case JOINED_AT -> spaceMember.get(SpaceMember_.joinedAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value:" + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<SpaceMember> sortRule,
      @Nonnull Root<SpaceMember> spaceMember,
      @Nonnull SpaceMemberCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof
        SpaceMemberSortRule(SpaceMemberSortField sortField, SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case LAST_NAME ->
            JpaSortRule.of(
                spaceMember.join(SpaceMember_.user).get(User_.lastName),
                cursor.getLastName(),
                sortDirection,
                cb);
        case JOINED_AT ->
            JpaSortRule.of(
                spaceMember.get(SpaceMember_.joinedAt), cursor.getJoinedAt(), sortDirection, cb);
      };
    } else {
      return null;
    }
  }
}
