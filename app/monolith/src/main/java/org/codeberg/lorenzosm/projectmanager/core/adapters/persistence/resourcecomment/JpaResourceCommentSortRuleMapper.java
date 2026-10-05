/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.resourcecomment;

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
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentSortRule;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceComment_;

@Dependent
public class JpaResourceCommentSortRuleMapper
    extends JpaAbstractSortRuleMapper<ResourceComment, ResourceCommentCursor> {

  @Inject
  public JpaResourceCommentSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, ResourceComment> resourceComment,
      @Nonnull ResourceCommentCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    return switch (sortRule) {
      case ResourceCommentSortRule resourceCommentSortRule ->
          switch (resourceCommentSortRule.sortField()) {
            case CREATED_AT ->
                JpaSortRule.of(
                    resourceComment.get(ResourceComment_.createdAt),
                    cursor.getCreatedAt(),
                    resourceCommentSortRule,
                    cb);
          };
      default -> throw new IllegalStateException("Unexpected value: " + sortRule);
    };
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, ResourceComment> resourceComment,
      @Nonnull ResourceCommentCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(resourceComment.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
