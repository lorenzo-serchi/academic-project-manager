/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resource;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaSortRule;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.AbstractTreeNode_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodeName_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodePath_;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceData_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource_;

@Dependent
public class JpaResourceSortRuleMapper extends JpaAbstractSortRuleMapper<Resource, ResourceCursor> {

  private final JpaUtils jpaUtils;

  @Inject
  public JpaResourceSortRuleMapper(@Nonnull EntityManager em, @Nonnull JpaUtils jpaUtils) {
    super(em);
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, Resource> resource,
      @Nonnull ResourceCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    return switch (sortRule) {
      case ResourceSortRule resourceSortRule ->
          switch (resourceSortRule.sortField()) {
            case DEPTH ->
                JpaSortRule.of(
                    resource.get(AbstractTreeNode_.depth), cursor.getDepth(), resourceSortRule, cb);
            case NAME ->
                JpaSortRule.of(
                    resource.get(AbstractTreeNode_.name).get(DefaultTreeNodeName_.nameText),
                    cursor.getName(),
                    resourceSortRule,
                    cb);
            case SIZE ->
                JpaSortRule.of(
                    cb.coalesce(
                        resource.get(Resource_.data).get(ResourceData_.size), cb.literal(0)),
                    cursor.getSize(),
                    resourceSortRule,
                    cb);
            case CREATED_AT ->
                JpaSortRule.of(
                    resource.get(Resource_.createdAt), cursor.getCreatedAt(), resourceSortRule, cb);
          };
      case TextSearchRelevanceSortRule searchRelevanceSortRule ->
          JpaSortRule.ofSimilarity(
              jpaUtils.trigramSimilarity(
                  resource.get(AbstractTreeNode_.fullPath).get(DefaultTreeNodePath_.pathText),
                  searchRelevanceSortRule.textSearchQuery()),
              cursor.getTextSearchRelevance(),
              searchRelevanceSortRule,
              cb);
      default -> throw new IllegalStateException("Unexpected value: " + sortRule);
    };
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, Resource> resource,
      @Nonnull ResourceCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(resource.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
