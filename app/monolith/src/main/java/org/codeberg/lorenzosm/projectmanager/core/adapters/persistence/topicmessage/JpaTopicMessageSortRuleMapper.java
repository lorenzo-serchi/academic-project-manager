/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.topicmessage;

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
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageSortRule;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessage;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessage_;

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
