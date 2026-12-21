/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query;

import static java.util.Collections.emptyList;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;

public class LabelListQuery extends ListQuery<Label, LabelListOptionalField, LabelCursor> {

  private final int childrenLimit;
  private final List<LabelSortRule> childrenSortRules;
  private final int ancestorsLimit;
  private final List<LabelSortRule> ancestorsSortRules;

  private <B extends Builder<B>> LabelListQuery(@Nonnull Builder<B> builder) {
    super(builder);
    this.childrenLimit = builder.childrenLimit;
    this.childrenSortRules = List.copyOf(builder.childrenSortRules);
    this.ancestorsLimit = builder.ancestorsLimit;
    this.ancestorsSortRules = List.copyOf(builder.ancestorsSortRules);
  }

  public static <B extends LabelListQuery.Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull LabelListQuery that) {
    final LabelListQuery.Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    builder.childrenLimit = that.childrenLimit;
    builder.childrenSortRules = that.ancestorsSortRules;
    builder.ancestorsLimit = that.ancestorsLimit;
    builder.ancestorsSortRules = that.ancestorsSortRules;
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull LabelCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull Instant now) {
    return new Builder<>(new LabelCursor(now));
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<LabelCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static @Nonnull LabelListQuery emptyQuery(@Nonnull Instant now) {
    return newBuilder(new LabelCursor(now)).build();
  }

  public int childrenLimit() {
    return childrenLimit;
  }

  public @Nonnull List<LabelSortRule> childrenSortRules() {
    return childrenSortRules;
  }

  public int ancestorsLimit() {
    return ancestorsLimit;
  }

  public @Nonnull List<LabelSortRule> ancestorsSortRules() {
    return ancestorsSortRules;
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, Label, LabelListOptionalField, LabelCursor> {
    private int childrenLimit = QueryRepository.DEFAULT_LIMIT;
    private List<LabelSortRule> childrenSortRules = emptyList();
    private int ancestorsLimit = QueryRepository.DEFAULT_LIMIT;
    private List<LabelSortRule> ancestorsSortRules = emptyList();

    private Builder(@Nonnull LabelCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<LabelCursor> cursor) {
      super(cursor);
    }

    public @Nonnull B ancestorsLimit(int ancestorsLimit) {
      this.ancestorsLimit = ancestorsLimit;
      return self();
    }

    public @Nonnull B ancestorsSortRules(@Nonnull List<LabelSortRule> ancestorsSortRules) {
      this.ancestorsSortRules = ancestorsSortRules;
      return self();
    }

    public @Nonnull B childrenLimit(int childrenLimit) {
      this.childrenLimit = childrenLimit;
      return self();
    }

    public @Nonnull B childrenSortRules(@Nonnull List<LabelSortRule> childrenSortRules) {
      this.childrenSortRules = childrenSortRules;
      return self();
    }

    public @Nonnull LabelListQuery build() {
      return new LabelListQuery(this);
    }
  }
}
