/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.query.FaqQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;

public class FaqListQuery extends ListQuery<Faq, FaqListOptionalField, FaqCursor> {

  private final List<LabelSortRule> labelsSortRules;
  private final int labelsLimit;
  private final HeadlineOptions answerHeadlineOptions;
  private final Integer answerSummaryCutoff;

  private <B extends Builder<B>> FaqListQuery(@Nonnull Builder<B> builder) {
    super(builder);
    labelsSortRules = List.copyOf(builder.labelsSortRules);
    labelsLimit = builder.labelsLimit;
    answerHeadlineOptions = builder.answerHeadlineOptions;
    answerSummaryCutoff = builder.answerSummaryCutoff;
  }

  public static <B extends FaqListQuery.Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull FaqListQuery that) {
    final FaqListQuery.Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    builder.labelsSortRules = List.copyOf(that.labelsSortRules);
    builder.labelsLimit = that.labelsLimit;
    builder.answerHeadlineOptions = that.answerHeadlineOptions;
    builder.answerSummaryCutoff = that.answerSummaryCutoff;
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull FaqCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<FaqCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static @Nonnull FaqListQuery emptyQuery(@Nonnull Instant now) {
    return FaqListQuery.newBuilder(new FaqCursor(now)).build();
  }

  public @Nonnull List<LabelSortRule> labelsSortRules() {
    return labelsSortRules;
  }

  public int labelsLimit() {
    return labelsLimit;
  }

  public @Nonnull HeadlineOptions answerHeadlineOptions() {
    return answerHeadlineOptions;
  }

  /** The cutoff length for the answer. */
  public @Nullable Integer answerSummaryCutoff() {
    return answerSummaryCutoff;
  }

  /** The cutoff length for the answer. */
  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, Faq, FaqListOptionalField, FaqCursor> {

    private List<LabelSortRule> labelsSortRules;
    private int labelsLimit = QueryRepository.MAX_LIMIT;
    private HeadlineOptions answerHeadlineOptions;
    private Integer answerSummaryCutoff = FaqQueryRepository.DEFAULT_ANSWER_SUMMARY_CUTOFF;

    private Builder(@Nonnull FaqCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<FaqCursor> cursor) {
      super(cursor);
    }

    public @Nonnull B labelsSortRules(@Nonnull List<LabelSortRule> labelsSortRules) {
      this.labelsSortRules = labelsSortRules;
      return self();
    }

    public @Nonnull B labelsLimit(int labelsLimit) {
      this.labelsLimit = labelsLimit;
      return self();
    }

    public B answerHeadlineOptions(@Nonnull HeadlineOptions answerHeadlineOptions) {
      this.answerHeadlineOptions = answerHeadlineOptions;
      return self();
    }

    public B answerSummaryCutoff(@Nullable Integer answerSummaryCutoff) {
      this.answerSummaryCutoff = answerSummaryCutoff;
      return self();
    }

    public @Nonnull FaqListQuery build() {
      return new FaqListQuery(this);
    }
  }
}
