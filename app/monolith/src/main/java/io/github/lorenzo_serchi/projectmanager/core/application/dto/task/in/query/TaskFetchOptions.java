/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class TaskFetchOptions {
  private final Set<TaskFetchOptionalField> fieldsToInclude;
  private final int labelsLimit;
  private final List<LabelSortRule> labelsSortRules;
  private final UserIdExt requesterUserId;

  private TaskFetchOptions(@Nonnull Builder builder) {
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    labelsSortRules = List.copyOf(builder.labelsSortRules);
    labelsLimit = builder.labelsLimit;
    requesterUserId = builder.requesterUserId;
  }

  public static @Nonnull TaskFetchOptions ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull Set<TaskFetchOptionalField> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nonnull List<LabelSortRule> labelsSortRules() {
    return labelsSortRules;
  }

  public int labelsLimit() {
    return labelsLimit;
  }

  public @Nullable UserIdExt requesterUserId() {
    return requesterUserId;
  }

  public static final class Builder {
    private Set<TaskFetchOptionalField> fieldsToInclude = new HashSet<>();
    private List<LabelSortRule> labelsSortRules = new ArrayList<>();
    private int labelsLimit = QueryRepository.DEFAULT_LIMIT;
    private UserIdExt requesterUserId;

    private Builder() {}

    public Builder fieldsToInclude(@Nonnull Set<TaskFetchOptionalField> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return this;
    }

    public Builder labelsSortRules(@Nonnull List<LabelSortRule> labelSortRules) {
      this.labelsSortRules = labelSortRules;
      return this;
    }

    public Builder labelsLimit(int labelsLimit) {
      this.labelsLimit = labelsLimit;
      return this;
    }

    public Builder requesterUserId(@Nullable UserIdExt requesterUserId) {
      this.requesterUserId = requesterUserId;
      return this;
    }

    public @Nonnull TaskFetchOptions build() {
      return new TaskFetchOptions(this);
    }
  }
}
