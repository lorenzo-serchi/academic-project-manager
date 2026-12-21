/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topicmessage;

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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage_;

@Dependent
public class JpaTopicMessageSortRuleMapper
    extends JpaAbstractSortRuleMapper<TopicMessage, TopicMessageCursor> {

  @Inject
  public JpaTopicMessageSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, TopicMessage> message,
      @Nonnull TopicMessageCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    if (sortRule instanceof TopicMessageSortRule fieldSortRule) {
      return switch (fieldSortRule.sortField()) {
        case CREATED_AT ->
            JpaSortRule.of(
                message.get(TopicMessage_.createdAt), cursor.getCreatedAt(), fieldSortRule, cb);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, TopicMessage> topicMessage,
      @Nonnull TopicMessageCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(topicMessage.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
