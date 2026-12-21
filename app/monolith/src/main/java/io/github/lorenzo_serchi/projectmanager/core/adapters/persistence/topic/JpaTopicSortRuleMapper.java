/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topic;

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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic_;

@Dependent
public class JpaTopicSortRuleMapper extends JpaAbstractSortRuleMapper<Topic, TopicCursor> {

  private final JpaUtils jpaUtils;

  @Inject
  public JpaTopicSortRuleMapper(@Nonnull JpaUtils jpaUtils, @Nonnull EntityManager em) {
    super(em);
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, Topic> topic,
      @Nonnull TopicCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    return switch (sortRule) {
      case TopicSortRule topicSortRule ->
          switch (topicSortRule.sortField()) {
            case LAST_ACTIVE_AT ->
                JpaSortRule.of(
                    topic.get(Topic_.lastActiveAt), cursor.getLastActiveAt(), topicSortRule, cb);
            case CREATED_AT ->
                JpaSortRule.of(
                    topic.get(Topic_.createdAt), cursor.getCreatedAt(), topicSortRule, cb);
          };
      case TextSearchRelevanceSortRule searchRelevanceSortRule ->
          JpaSortRule.ofSimilarity(
              jpaUtils.textSearchQueryRelevance(
                  topic.get(Topic_.searchVector), searchRelevanceSortRule.textSearchQuery()),
              cursor.getTextSearchRelevance(),
              searchRelevanceSortRule,
              cb);
      default -> throw new IllegalStateException("Unexpected value: " + sortRule);
    };
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, Topic> topic, @Nonnull TopicCursor cursor, @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(topic.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
