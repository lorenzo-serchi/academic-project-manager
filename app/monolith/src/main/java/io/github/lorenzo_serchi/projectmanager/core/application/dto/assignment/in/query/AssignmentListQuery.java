/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query;

import static java.util.Collections.emptyList;
import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.query.AssignmentQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;

public final class AssignmentListQuery
    extends ListQuery<Assignment, AssignmentListOptionalField, AssignmentCursor> {

  private final int labelsLimit;
  private final List<LabelSortRule> labelsSortRules;
  private final int advisorsLimit;
  private final List<SpaceMemberSortRule> advisorsSortRules;
  private final Set<SpaceMemberListOptionalField> advisorsFieldsToInclude;
  private final int taskStatementSummaryCutoff;

  private <B extends Builder<B>> AssignmentListQuery(@Nonnull Builder<B> builder) {
    super(builder);
    labelsLimit = builder.labelsLimit;
    labelsSortRules = builder.labelsSortRules;
    advisorsLimit = builder.advisorsLimit;
    advisorsSortRules = builder.advisorsSortRules;
    advisorsFieldsToInclude = builder.advisorsFieldsToInclude;
    taskStatementSummaryCutoff = builder.taskStatementSummaryCutoff;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull AssignmentListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    builder.labelsLimit = that.labelsLimit;
    builder.labelsSortRules = that.labelsSortRules;
    builder.advisorsLimit = that.advisorsLimit;
    builder.advisorsSortRules = that.advisorsSortRules;
    builder.advisorsFieldsToInclude = that.advisorsFieldsToInclude;
    builder.taskStatementSummaryCutoff = that.taskStatementSummaryCutoff();
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull AssignmentCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<AssignmentCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static @Nonnull AssignmentListQuery emptyQuery(@Nonnull Instant now) {
    return AssignmentListQuery.newBuilder(new AssignmentCursor(now)).build();
  }

  public int labelsLimit() {
    return labelsLimit;
  }

  public @Nonnull List<LabelSortRule> labelsSortRules() {
    return labelsSortRules;
  }

  public int advisorsLimit() {
    return advisorsLimit;
  }

  public @Nonnull List<SpaceMemberSortRule> advisorsSortRules() {
    return advisorsSortRules;
  }

  public @Nonnull Set<SpaceMemberListOptionalField> advisorsFieldsToInclude() {
    return advisorsFieldsToInclude;
  }

  public int taskStatementSummaryCutoff() {
    return taskStatementSummaryCutoff;
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, Assignment, AssignmentListOptionalField, AssignmentCursor> {
    private int labelsLimit = QueryRepository.DEFAULT_LIMIT;
    private List<LabelSortRule> labelsSortRules = emptyList();
    private int advisorsLimit = QueryRepository.DEFAULT_LIMIT;
    private List<SpaceMemberSortRule> advisorsSortRules = emptyList();
    private Set<SpaceMemberListOptionalField> advisorsFieldsToInclude = emptySet();
    private int taskStatementSummaryCutoff =
        AssignmentQueryRepository.DEFAULT_TASK_STATEMENT_SUMMARY_CUTOFF;

    private Builder(@Nonnull AssignmentCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<AssignmentCursor> cursor) {
      super(cursor);
    }

    public @Nonnull B labelsLimit(int labelsLimit) {
      this.labelsLimit = labelsLimit;
      return self();
    }

    public @Nonnull B labelsSortRules(@Nonnull List<LabelSortRule> labelsSortRules) {
      this.labelsSortRules = labelsSortRules;
      return self();
    }

    public @Nonnull B advisorsLimit(int advisorsLimit) {
      this.advisorsLimit = advisorsLimit;
      return self();
    }

    public @Nonnull B advisorsSortRules(@Nonnull List<SpaceMemberSortRule> advisorsSortRules) {
      this.advisorsSortRules = advisorsSortRules;
      return self();
    }

    public @Nonnull B advisorsFieldsToInclude(
        @Nonnull Set<SpaceMemberListOptionalField> advisorsFieldsToInclude) {
      this.advisorsFieldsToInclude = advisorsFieldsToInclude;
      return self();
    }

    public B taskStatementSummaryCutoff(int cutoff) {
      this.taskStatementSummaryCutoff = cutoff;
      return self();
    }

    public @Nonnull AssignmentListQuery build() {
      return new AssignmentListQuery(this);
    }
  }
}
