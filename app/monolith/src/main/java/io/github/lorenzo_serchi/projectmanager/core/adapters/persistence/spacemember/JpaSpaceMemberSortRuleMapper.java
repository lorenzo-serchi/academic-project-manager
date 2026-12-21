/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember;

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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User_;

@Dependent
public class JpaSpaceMemberSortRuleMapper
    extends JpaAbstractSortRuleMapper<SpaceMember, SpaceMemberCursor> {

  @Inject
  public JpaSpaceMemberSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, SpaceMember> spaceMember,
      @Nonnull SpaceMemberCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    if (sortRule instanceof SpaceMemberSortRule spaceMemberSortRule) {
      return switch (spaceMemberSortRule.sortField()) {
        case LAST_NAME ->
            JpaSortRule.of(
                ctx.join(spaceMember, SpaceMember_.user).get(User_.lastName),
                cursor.getLastName(),
                spaceMemberSortRule,
                cb);
        case JOINED_AT ->
            JpaSortRule.of(
                spaceMember.get(SpaceMember_.joinedAt),
                cursor.getJoinedAt(),
                spaceMemberSortRule,
                cb);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, SpaceMember> spaceMember,
      @Nonnull SpaceMemberCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(spaceMember.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
