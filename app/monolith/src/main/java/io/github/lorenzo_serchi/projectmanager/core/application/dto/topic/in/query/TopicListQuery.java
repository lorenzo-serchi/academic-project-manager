/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query;

import static java.util.Collections.emptyList;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.query.TopicQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;

public class TopicListQuery extends ListQuery<Topic, TopicListOptionalField, TopicCursor> {

  private final List<TopicMessageSortRule> rootMessagesSortRules;
  private final int rootMessagesLimit;
  private final List<LabelSortRule> labelsSortRules;
  private final int labelsLimit;
  private final HeadlineOptions bodyHeadlineOptions;
  private final Integer bodySummaryCutoff;

  private <B extends Builder<B>> TopicListQuery(@Nonnull Builder<B> builder) {
    super(builder);
    rootMessagesSortRules = List.copyOf(builder.rootMessagesSortRules);
    rootMessagesLimit = builder.rootMessagesLimit;
    labelsSortRules = List.copyOf(builder.labelsSortRules);
    labelsLimit = builder.labelsLimit;
    bodyHeadlineOptions = builder.bodyHeadlineOptions;
    bodySummaryCutoff = builder.bodySummaryCutoff;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull TopicListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    builder.rootMessagesSortRules = List.copyOf(that.rootMessagesSortRules);
    builder.rootMessagesLimit = that.rootMessagesLimit;
    builder.labelsSortRules = List.copyOf(that.labelsSortRules);
    builder.labelsLimit = that.labelsLimit;
    builder.bodyHeadlineOptions = that.bodyHeadlineOptions;
    builder.bodySummaryCutoff = that.bodySummaryCutoff;
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull TopicCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<TopicCursor> pagination) {
    return new Builder<>(pagination);
  }

  public @Nonnull List<TopicMessageSortRule> rootMessagesSortRules() {
    return rootMessagesSortRules;
  }

  public int rootMessagesLimit() {
    return rootMessagesLimit;
  }

  public @Nonnull List<LabelSortRule> labelsSortRules() {
    return labelsSortRules;
  }

  public int labelsLimit() {
    return labelsLimit;
  }

  public @Nonnull HeadlineOptions bodyHeadlineOptions() {
    return bodyHeadlineOptions;
  }

  public @Nullable Integer bodySummaryCutoff() {
    return bodySummaryCutoff;
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, Topic, TopicListOptionalField, TopicCursor> {
    private List<TopicMessageSortRule> rootMessagesSortRules = emptyList();
    private int rootMessagesLimit = QueryRepository.DEFAULT_LIMIT;
    private List<LabelSortRule> labelsSortRules = emptyList();
    private int labelsLimit = QueryRepository.DEFAULT_LIMIT;
    private HeadlineOptions bodyHeadlineOptions =
        TopicQueryRepository.DEFAULT_BODY_HEADLINE_OPTIONS;
    private Integer bodySummaryCutoff = TopicQueryRepository.DEFAULT_BODY_SUMMARY_CUTOFF;

    private Builder(@Nonnull TopicCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<TopicCursor> cursor) {
      super(cursor);
    }

    public @Nonnull B rootMessagesSortRules(
        @Nonnull List<TopicMessageSortRule> rootMessagesSortRules) {
      this.rootMessagesSortRules = rootMessagesSortRules;
      return self();
    }

    public @Nonnull B rootMessagesLimit(int rootMessagesLimit) {
      this.rootMessagesLimit = rootMessagesLimit;
      return self();
    }

    public @Nonnull B labelsSortRules(@Nonnull List<LabelSortRule> labelsSortRules) {
      this.labelsSortRules = labelsSortRules;
      return self();
    }

    public @Nonnull B labelsLimit(int labelsLimit) {
      this.labelsLimit = labelsLimit;
      return self();
    }

    public @Nonnull B bodyHeadlineOptions(@Nonnull HeadlineOptions options) {
      this.bodyHeadlineOptions = options;
      return self();
    }

    public @Nonnull B bodySummaryCutoff(@Nullable Integer bodySummaryCutoff) {
      this.bodySummaryCutoff = bodySummaryCutoff;
      return self();
    }

    public @Nonnull TopicListQuery build() {
      return new TopicListQuery(this);
    }
  }
}
