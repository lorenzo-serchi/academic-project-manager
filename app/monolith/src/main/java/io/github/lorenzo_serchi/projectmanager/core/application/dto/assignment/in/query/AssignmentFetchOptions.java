/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class AssignmentFetchOptions {
  private final Set<AssignmentFetchOptionalField> fieldsToInclude;
  private final List<SpaceMemberSortRule> advisorsSortRules;
  private final int advisorsLimit;
  private final List<LabelSortRule> labelsSortRules;
  private final int labelsLimit;
  private final UserIdExt requesterUserId;

  private AssignmentFetchOptions(@Nonnull Builder builder) {
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    advisorsSortRules = List.copyOf(builder.advisorsSortRules);
    advisorsLimit = builder.advisorsLimit;
    labelsSortRules = List.copyOf(builder.labelsSortRules);
    labelsLimit = builder.labelsLimit;
    requesterUserId = builder.requesterUserId;
  }

  public static @Nonnull AssignmentFetchOptions ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull Set<AssignmentFetchOptionalField> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nonnull List<SpaceMemberSortRule> advisorsSortRules() {
    return advisorsSortRules;
  }

  public int advisorsLimit() {
    return advisorsLimit;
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
    private Set<AssignmentFetchOptionalField> fieldsToInclude = new HashSet<>();
    private int advisorsLimit = QueryRepository.DEFAULT_LIMIT;
    private List<SpaceMemberSortRule> advisorsSortRules = new ArrayList<>();
    private int labelsLimit = QueryRepository.DEFAULT_LIMIT;
    private List<LabelSortRule> labelsSortRules = new ArrayList<>();
    private UserIdExt requesterUserId;

    private Builder() {}

    public Builder fieldsToInclude(@Nonnull Set<AssignmentFetchOptionalField> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return this;
    }

    public Builder advisorsSortRules(@Nonnull List<SpaceMemberSortRule> advisorsSortRules) {
      this.advisorsSortRules = advisorsSortRules;
      return this;
    }

    public Builder advisorsLimit(int advisorsLimit) {
      this.advisorsLimit = advisorsLimit;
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

    public @Nonnull AssignmentFetchOptions build() {
      return new AssignmentFetchOptions(this);
    }
  }
}
