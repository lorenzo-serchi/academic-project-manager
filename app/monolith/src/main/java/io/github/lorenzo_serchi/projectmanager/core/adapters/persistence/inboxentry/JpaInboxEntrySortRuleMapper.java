/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.inboxentry;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Join;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaSortRule;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntryCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntrySortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update_;

@Dependent
public class JpaInboxEntrySortRuleMapper
    extends JpaAbstractSortRuleMapper<InboxEntry, InboxEntryCursor> {

  @Inject
  public JpaInboxEntrySortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, InboxEntry> inboxEntry,
      @Nonnull InboxEntryCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    if (sortRule instanceof InboxEntrySortRule fieldSortRule) {
      return switch (fieldSortRule.sortField()) {
        case CREATED_AT -> {
          final Join<InboxEntry, Update> inboxEntryUpdate =
              ctx.join(inboxEntry, InboxEntry_.update);
          yield JpaSortRule.of(
              inboxEntryUpdate.get(Update_.createdAt), cursor.getCreatedAt(), fieldSortRule, cb);
        }
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, InboxEntry> inboxEntry,
      @Nonnull InboxEntryCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(inboxEntry.get(InboxEntry_.inboxEntryId), cursor.getId(), cb);
  }
}
