/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User_;

@Dependent
public class JpaUserSortRuleMapper extends JpaAbstractSortRuleMapper<User, UserCursor> {

  @Inject
  public JpaUserSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, User> user,
      @Nonnull UserCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nullable JpaContext ctx) {
    if (sortRule instanceof UserSortRule userSortRule) {
      return switch (userSortRule.sortField()) {
        case LAST_NAME ->
            JpaSortRule.of(user.get(User_.lastName), cursor.getLastName(), userSortRule, cb);
        case CREATED_AT ->
            JpaSortRule.of(user.get(User_.createdAt), cursor.getCreatedAt(), userSortRule, cb);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, User> user, @Nonnull UserCursor cursor, @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(user.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
