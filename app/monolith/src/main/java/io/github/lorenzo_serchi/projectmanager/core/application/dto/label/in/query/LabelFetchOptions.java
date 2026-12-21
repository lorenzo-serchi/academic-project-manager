/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class LabelFetchOptions {
  private final List<LabelSortRule> childrenSortRules;
  private final int childrenLimit;
  private final Set<LabelFetchOptionalField> fieldsToInclude;
  private final List<LabelSortRule> ancestorsSortRules;
  private final int ancestorsLimit;
  private final UserIdExt requesterUserId;

  private LabelFetchOptions(@Nonnull Builder builder) {
    childrenSortRules = List.copyOf(builder.childrenSortRules);
    childrenLimit = builder.childrenLimit;
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    ancestorsSortRules = List.copyOf(builder.ancestorsSortRules);
    ancestorsLimit = builder.ancestorsLimit;
    requesterUserId = builder.requesterUserId;
  }

  public static @Nonnull LabelFetchOptions ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull List<LabelSortRule> childrenSortRules() {
    return childrenSortRules;
  }

  public int childrenLimit() {
    return childrenLimit;
  }

  public @Nonnull Set<LabelFetchOptionalField> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nonnull List<LabelSortRule> ancestorsSortRules() {
    return ancestorsSortRules;
  }

  public int ancestorsLimit() {
    return ancestorsLimit;
  }

  public @Nullable UserIdExt requesterUserId() {
    return requesterUserId;
  }

  public static final class Builder {
    private List<LabelSortRule> childrenSortRules = new ArrayList<>();
    private int childrenLimit = QueryRepository.DEFAULT_LIMIT;
    private Set<LabelFetchOptionalField> fieldsToInclude = new HashSet<>();
    private List<LabelSortRule> ancestorsSortRules = new ArrayList<>();
    private int ancestorsLimit = QueryRepository.DEFAULT_LIMIT;
    private UserIdExt requesterUserId;

    private Builder() {}

    public Builder childrenSortRules(@Nonnull List<LabelSortRule> childrenSortRules) {
      this.childrenSortRules = childrenSortRules;
      return this;
    }

    public Builder childrenLimit(int childrenLimit) {
      this.childrenLimit = childrenLimit;
      return this;
    }

    public Builder fieldsToInclude(@Nonnull Set<LabelFetchOptionalField> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return this;
    }

    public Builder ancestorsSortRules(@Nonnull List<LabelSortRule> ancestorsSortRules) {
      this.ancestorsSortRules = ancestorsSortRules;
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

    public @Nonnull LabelFetchOptions build() {
      return new LabelFetchOptions(this);
    }
  }
}
