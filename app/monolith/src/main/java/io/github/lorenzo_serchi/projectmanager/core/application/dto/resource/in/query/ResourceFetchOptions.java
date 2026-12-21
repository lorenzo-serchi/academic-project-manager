/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class ResourceFetchOptions {
  private final Set<ResourceFetchOptionalField> fieldsToInclude;
  private final List<LabelSortRule> labelsSortRules;
  private final int labelsLimit;
  private final List<ResourceSortRule> childrenSortRules;
  private final int childrenLimit;
  private final int ancestorsLimit;
  private final UserIdExt requesterUserId;

  private ResourceFetchOptions(@Nonnull Builder builder) {
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    labelsSortRules = List.copyOf(builder.labelsSortRules);
    labelsLimit = builder.labelsLimit;
    childrenSortRules = List.copyOf(builder.childrenSortRules);
    childrenLimit = builder.childrenLimit;
    ancestorsLimit = builder.ancestorsLimit;
    requesterUserId = builder.requesterUserId;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static @Nonnull ResourceFetchOptions ofDefault() {
    return newBuilder().build();
  }

  public @Nonnull Set<ResourceFetchOptionalField> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nonnull List<LabelSortRule> labelsSortRules() {
    return labelsSortRules;
  }

  public int labelsLimit() {
    return labelsLimit;
  }

  public @Nonnull List<ResourceSortRule> childrenSortRules() {
    return childrenSortRules;
  }

  public int childrenLimit() {
    return childrenLimit;
  }

  public int ancestorsLimit() {
    return ancestorsLimit;
  }

  public @Nullable UserIdExt requesterUserId() {
    return requesterUserId;
  }

  public static final class Builder {
    private Set<ResourceFetchOptionalField> fieldsToInclude = new HashSet<>();
    private List<LabelSortRule> labelsSortRules = new ArrayList<>();
    private int labelsLimit = QueryRepository.DEFAULT_LIMIT;
    private List<ResourceSortRule> childrenSortRules = new ArrayList<>();
    private int childrenLimit = QueryRepository.DEFAULT_LIMIT;
    private int ancestorsLimit = QueryRepository.DEFAULT_LIMIT;
    private UserIdExt requesterUserId;

    private Builder() {}

    public Builder childrenSortRules(@Nonnull List<ResourceSortRule> childrenSortRules) {
      this.childrenSortRules = childrenSortRules;
      return this;
    }

    public Builder fieldsToInclude(@Nonnull Set<ResourceFetchOptionalField> fieldsToInclude) {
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

    public Builder childrenLimit(int childrenLimit) {
      this.childrenLimit = childrenLimit;
      return this;
    }

    public Builder ancestorsLimit(int ancestorsLimit) {
      this.ancestorsLimit = ancestorsLimit;
      return this;
    }

    public Builder requesterUserId(@Nullable UserIdExt requesterUserId) {
      this.requesterUserId = requesterUserId;
      return this;
    }

    public @Nonnull ResourceFetchOptions build() {
      return new ResourceFetchOptions(this);
    }
  }
}
