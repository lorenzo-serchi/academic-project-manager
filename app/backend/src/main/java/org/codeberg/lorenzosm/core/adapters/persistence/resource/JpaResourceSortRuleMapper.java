/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.resource;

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
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceCursor;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSortRule;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSortRule.ResourceSortField;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData_;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName_;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource_;

@Dependent
public class JpaResourceSortRuleMapper extends JpaBaseSortRuleMapper<Resource, ResourceCursor> {

  @Nonnull
  @Override
  protected Expression<?> mapField(
      @Nonnull FieldSortRule<Resource> fieldSortRule, @Nonnull Root<Resource> resource) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof ResourceSortField resourceSortField) {
      return switch (resourceSortField) {
        case NAME -> resource.get(Resource_.name).get(ResourceName_.nameText);
        case SIZE -> resource.get(Resource_.data).get(ResourceData_.size);
        case CREATED_AT -> resource.get(Resource_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<Resource> sortRule,
      @Nonnull Root<Resource> resource,
      @Nonnull ResourceCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof
        ResourceSortRule(ResourceSortField sortField, SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case NAME ->
            JpaSortRule.of(
                resource.get(Resource_.name).get(ResourceName_.nameText),
                cursor.getName(),
                sortDirection,
                cb);
        case SIZE ->
            JpaSortRule.of(
                cb.coalesce(resource.get(Resource_.data).get(ResourceData_.size), cb.literal(0)),
                cursor.getSize(),
                sortDirection,
                cb);
        case CREATED_AT ->
            JpaSortRule.of(
                resource.get(Resource_.createdAt), cursor.getCreatedAt(), sortDirection, cb);
      };
    } else {
      return null;
    }
  }
}
