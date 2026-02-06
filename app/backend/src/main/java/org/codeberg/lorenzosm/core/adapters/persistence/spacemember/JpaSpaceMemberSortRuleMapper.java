/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberSortRule.SpaceMemberSortField;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.core.domain.model.user.User_;

@Dependent
public class JpaSpaceMemberSortRuleMapper extends JpaBaseSortRuleMapper<SpaceMember> {

  @Override
  protected @Nonnull Expression<?> getSortTarget(
      @Nonnull SingletonSortRule<SpaceMember> singletonSortRule,
      @Nonnull Root<SpaceMember> spaceMember) {
    final SortField sortField = singletonSortRule.sortField();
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
}
