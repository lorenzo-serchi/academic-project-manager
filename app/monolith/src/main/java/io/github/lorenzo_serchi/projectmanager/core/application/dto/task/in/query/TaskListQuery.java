/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query;

import static java.util.Collections.emptyList;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.query.TaskQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;

public class TaskListQuery extends ListQuery<Task, TaskListOptionalField, TaskCursor> {

  private final HeadlineOptions statementHeadlineOptions;
  private final Integer statementSummaryCutoff;
  private final List<LabelSortRule> labelsSortRules;
  private final int labelsLimit;

  private <B extends Builder<B>> TaskListQuery(@Nonnull Builder<B> builder) {
    super(builder);
    this.statementHeadlineOptions = builder.statementHeadlineOptions;
    this.statementSummaryCutoff = builder.statementSummaryCutoff;
    this.labelsSortRules = List.copyOf(builder.labelsSortRules);
    this.labelsLimit = builder.labelsLimit;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull TaskListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    builder.statementHeadlineOptions = that.statementHeadlineOptions;
    builder.statementSummaryCutoff = that.statementSummaryCutoff;
    builder.labelsSortRules = List.copyOf(that.labelsSortRules);
    builder.labelsLimit = that.labelsLimit;
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull TaskCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<TaskCursor> pagination) {
    return new Builder<>(pagination);
  }

  public @Nonnull List<LabelSortRule> labelsSortRules() {
    return labelsSortRules;
  }

  public int labelsLimit() {
    return labelsLimit;
  }

  /** The options for the statement headline. */
  public @Nonnull HeadlineOptions statementHeadlineOptions() {
    return statementHeadlineOptions;
  }

  /** The maximum number of characters for task statements. */
  public @Nullable Integer statementSummaryCutoff() {
    return statementSummaryCutoff;
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, Task, TaskListOptionalField, TaskCursor> {
    private HeadlineOptions statementHeadlineOptions =
        TaskQueryRepository.DEFAULT_STATEMENT_HEADLINE_OPTIONS;
    private Integer statementSummaryCutoff = TaskQueryRepository.DEFAULT_STATEMENT_SUMMARY_CUTOFF;
    private List<LabelSortRule> labelsSortRules = emptyList();
    private int labelsLimit = QueryRepository.MAX_LIMIT;

    private Builder(@Nonnull TaskCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<TaskCursor> cursor) {
      super(cursor);
    }

    public B statementHeadlineOptions(@Nonnull HeadlineOptions headlineOptions) {
      this.statementHeadlineOptions = headlineOptions;
      return self();
    }

    public B statementSummaryCutoff(@Nullable Integer cutoff) {
      this.statementSummaryCutoff = cutoff;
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

    public @Nonnull TaskListQuery build() {
      return new TaskListQuery(this);
    }
  }
}
