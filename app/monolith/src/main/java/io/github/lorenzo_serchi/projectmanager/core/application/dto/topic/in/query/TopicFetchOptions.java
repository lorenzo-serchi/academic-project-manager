/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class TopicFetchOptions {
  private final List<TopicMessageSortRule> rootMessagesSortRules;
  private final int rootMessagesLimit;
  private final List<LabelSortRule> labelsSortRules;
  private final int labelsLimit;
  private final Set<TopicFetchOptionalField> fieldsToInclude;
  private final UserIdExt requesterUserId;

  private TopicFetchOptions(@Nonnull Builder builder) {
    rootMessagesSortRules = List.copyOf(builder.rootMessagesSortRules);
    rootMessagesLimit = builder.rootMessagesLimit;
    labelsSortRules = List.copyOf(builder.labelsSortRules);
    labelsLimit = builder.labelsLimit;
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    requesterUserId = builder.requesterUserId;
  }

  public static @Nonnull TopicFetchOptions ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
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

  public @Nonnull Set<TopicFetchOptionalField> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nullable UserIdExt requesterUserId() {
    return requesterUserId;
  }

  public static final class Builder {
    private List<TopicMessageSortRule> rootMessagesSortRules = new ArrayList<>();
    private int rootMessagesLimit = QueryRepository.DEFAULT_LIMIT;
    private List<LabelSortRule> labelsSortRules = new ArrayList<>();
    private int labelsLimit = QueryRepository.DEFAULT_LIMIT;
    private Set<TopicFetchOptionalField> fieldsToInclude = new HashSet<>();
    private UserIdExt requesterUserId;

    private Builder() {}

    public Builder rootMessagesSortRules(@Nonnull List<TopicMessageSortRule> sortRules) {
      this.rootMessagesSortRules = sortRules;
      return this;
    }

    public Builder rootMessagesLimit(int limit) {
      this.rootMessagesLimit = limit;
      return this;
    }

    public Builder labelsSortRules(@Nonnull List<LabelSortRule> labelSortRules) {
      this.labelsSortRules = labelSortRules;
      return this;
    }

    public Builder labelsLimit(int limit) {
      this.labelsLimit = limit;
      return this;
    }

    public Builder fieldsToInclude(@Nonnull Set<TopicFetchOptionalField> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return this;
    }

    public Builder requesterUserId(@Nullable UserIdExt requesterUserId) {
      this.requesterUserId = requesterUserId;
      return this;
    }

    public @Nonnull TopicFetchOptions build() {
      return new TopicFetchOptions(this);
    }
  }
}
