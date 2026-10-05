/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.request;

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
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestSortRule;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request_;

@Dependent
public class JpaRequestSortRuleMapper extends JpaAbstractSortRuleMapper<Request, RequestCursor> {

  @Inject
  public JpaRequestSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, Request> request,
      @Nonnull RequestCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    if (sortRule instanceof RequestSortRule requestSortRule) {
      return switch (requestSortRule.sortField()) {
        case CREATED_AT ->
            JpaSortRule.of(
                request.get(Request_.createdAt), cursor.getCreatedAt(), requestSortRule, cb);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, Request> request,
      @Nonnull RequestCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(request.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
