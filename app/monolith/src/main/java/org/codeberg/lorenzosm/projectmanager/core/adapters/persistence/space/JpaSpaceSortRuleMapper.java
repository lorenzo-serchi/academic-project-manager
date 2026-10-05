/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.space;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.JoinType;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaSortRule;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaContext;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query.SpaceCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query.SpaceSortRule;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceName_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatistic_;

@Dependent
public class JpaSpaceSortRuleMapper extends JpaAbstractSortRuleMapper<Space, SpaceCursor> {

  private final JpaUtils jpaUtils;

  @Inject
  public JpaSpaceSortRuleMapper(@Nonnull JpaUtils jpaUtils, @Nonnull EntityManager em) {
    super(em);
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, Space> space,
      @Nonnull SpaceCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    return switch (sortRule) {
      case SpaceSortRule spaceSortRule ->
          switch (spaceSortRule.sortField()) {
            case NAME ->
                JpaSortRule.of(
                    space.get(Space_.name).get(SpaceName_.nameText),
                    cursor.getName(),
                    spaceSortRule,
                    cb);
            case CREATED_AT ->
                JpaSortRule.of(
                    space.get(Space_.createdAt), cursor.getCreatedAt(), spaceSortRule, cb);
            case MEMBERS_COUNT -> {
              final var membersCount =
                  ctx.joinOnKey(
                      space, Space_.statistics, SpaceStatisticType.MEMBERS, JoinType.LEFT);
              membersCount.on(cb.equal(membersCount.key(), SpaceStatisticType.MEMBERS));
              yield JpaSortRule.of(
                  membersCount.get(SpaceStatistic_.value),
                  cursor.getMembersCount(),
                  spaceSortRule,
                  cb);
            }
          };
      case TextSearchRelevanceSortRule searchRelevanceSortRule ->
          JpaSortRule.ofSimilarity(
              jpaUtils.textSearchQueryRelevance(
                  space.get(Space_.searchVector), searchRelevanceSortRule.textSearchQuery()),
              cursor.getTextSearchRelevance(),
              searchRelevanceSortRule,
              cb);
      default -> throw new IllegalStateException("Unexpected value: " + sortRule);
    };
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, Space> space, @Nonnull SpaceCursor cursor, @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(space.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
