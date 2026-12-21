/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query;

import static java.util.Collections.emptyList;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;

public class ResourceListQuery
    extends ListQuery<Resource, ResourceListOptionalField, ResourceCursor> {

  private final int labelsLimit;
  private final List<LabelSortRule> labelsSortRules;
  private final int childrenLimit;
  private final List<ResourceSortRule> childrenSortRules;
  private final int ancestorsLimit;
  private final List<ResourceSortRule> ancestorsSortRules;

  private <B extends Builder<B>> ResourceListQuery(@Nonnull Builder<B> builder) {
    super(builder);
    this.labelsLimit = builder.labelsLimit;
    this.labelsSortRules = List.copyOf(builder.labelsSortRules);
    this.childrenLimit = builder.childrenLimit;
    this.childrenSortRules = List.copyOf(builder.childrenSortRules);
    this.ancestorsLimit = builder.ancestorsLimit;
    this.ancestorsSortRules = List.copyOf(builder.ancestorsSortRules);
  }

  public static <B extends Builder<B>> @Nonnull ResourceListQuery emptyQuery(@Nonnull Instant now) {
    return newBuilder(now).build();
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull ResourceListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    builder.labelsLimit = that.labelsLimit;
    builder.childrenLimit = that.childrenLimit;
    builder.childrenSortRules = that.ancestorsSortRules;
    builder.ancestorsLimit = that.ancestorsLimit;
    builder.ancestorsSortRules = that.ancestorsSortRules;
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull ResourceCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull Instant now) {
    return new Builder<>(new ResourceCursor(now));
  }

  public static <B extends ResourceListQuery.Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<ResourceCursor> pagination) {
    return new Builder<>(pagination);
  }

  public int labelsLimit() {
    return labelsLimit;
  }

  public @Nonnull List<LabelSortRule> labelsSortRules() {
    return labelsSortRules;
  }

  public int childrenLimit() {
    return childrenLimit;
  }

  public @Nonnull List<ResourceSortRule> childrenSortRules() {
    return childrenSortRules;
  }

  public int ancestorsLimit() {
    return ancestorsLimit;
  }

  public @Nonnull List<ResourceSortRule> ancestorsSortRules() {
    return ancestorsSortRules;
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, Resource, ResourceListOptionalField, ResourceCursor> {
    private int labelsLimit = QueryRepository.DEFAULT_LIMIT;
    private List<LabelSortRule> labelsSortRules = emptyList();
    private int childrenLimit = QueryRepository.DEFAULT_LIMIT;
    private List<ResourceSortRule> childrenSortRules = emptyList();
    private int ancestorsLimit = QueryRepository.DEFAULT_LIMIT;
    private List<ResourceSortRule> ancestorsSortRules = emptyList();

    private Builder(@Nonnull ResourceCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<ResourceCursor> cursor) {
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

    public @Nonnull B ancestorsLimit(int ancestorsLimit) {
      this.ancestorsLimit = ancestorsLimit;
      return self();
    }

    public @Nonnull B ancestorsSortRules(@Nonnull List<ResourceSortRule> ancestorsSortRules) {
      this.ancestorsSortRules = ancestorsSortRules;
      return self();
    }

    public @Nonnull B childrenLimit(int childrenLimit) {
      this.childrenLimit = childrenLimit;
      return self();
    }

    public @Nonnull B childrenSortRules(@Nonnull List<ResourceSortRule> childrenSortRules) {
      this.childrenSortRules = childrenSortRules;
      return self();
    }

    public @Nonnull ResourceListQuery build() {
      return new ResourceListQuery(this);
    }
  }
}
