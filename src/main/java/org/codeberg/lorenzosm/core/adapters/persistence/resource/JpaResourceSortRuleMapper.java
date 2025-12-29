/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.resource;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSortRule.ResourceSortField;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData_;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName_;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource_;

@Dependent
public class JpaResourceSortRuleMapper extends JpaBaseSortRuleMapper<Resource> {

  @Nonnull
  @Override
  protected Expression<?> getSortTarget(
      @Nonnull SingletonSortRule<Resource> singletonSortRule,
      @Nonnull Root<Resource> resource) {
    final SortField sortField = singletonSortRule.sortField();
    if(sortField instanceof ResourceSortField resourceSortField){
      return switch (resourceSortField){
        case NAME -> resource.get(Resource_.name).get(ResourceName_.nameText);
        case SIZE -> resource.get(Resource_.data).get(ResourceData_.size);
        case CREATED_AT -> resource.get(Resource_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }
}
