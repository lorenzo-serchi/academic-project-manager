/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicBody;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicUrgency;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public class TopicCreationCommand {

  private final AssignmentIdExt assignmentId;
  private final TopicTitle title;
  private final TopicBody body;
  private final UserIdExt creatorUserId;
  private final TopicUrgency urgency;
  private final Set<LabelIdExt> labelIds;

  private TopicCreationCommand(@Nonnull Builder builder) {
    assignmentId = Objects.requireNonNull(builder.assignmentId);
    title = Objects.requireNonNull(builder.title);
    body = Objects.requireNonNull(builder.body);
    creatorUserId = Objects.requireNonNull(builder.creatorUserId);
    urgency = Objects.requireNonNull(builder.urgency);
    labelIds = Objects.requireNonNull(builder.labelIds);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull AssignmentIdExt assignmentId() {
    return assignmentId;
  }

  public @Nonnull TopicTitle title() {
    return title;
  }

  public @Nonnull TopicBody body() {
    return body;
  }

  public @Nonnull UserIdExt creatorUserId() {
    return creatorUserId;
  }

  public @Nonnull TopicUrgency urgency() {
    return urgency;
  }

  public @Nonnull Set<LabelIdExt> labelIds() {
    return labelIds;
  }

  public static final class Builder {

    private AssignmentIdExt assignmentId;
    private TopicTitle title;
    private TopicBody body;
    private UserIdExt creatorUserId;
    private TopicUrgency urgency;
    private Set<LabelIdExt> labelIds = new HashSet<>();

    private Builder() {}

    public Builder assignmentId(@Nonnull AssignmentIdExt assignmentId) {
      this.assignmentId = assignmentId;
      return this;
    }

    public Builder title(@Nonnull TopicTitle title) {
      this.title = title;
      return this;
    }

    public Builder body(@Nonnull TopicBody body) {
      this.body = body;
      return this;
    }

    public Builder creatorUserId(@Nonnull UserIdExt creatorUserId) {
      this.creatorUserId = creatorUserId;
      return this;
    }

    public Builder urgency(@Nonnull TopicUrgency urgency) {
      this.urgency = urgency;
      return this;
    }

    public Builder labelIds(@Nonnull Set<LabelIdExt> labelIds) {
      this.labelIds = labelIds;
      return this;
    }

    public TopicCreationCommand build() {
      return new TopicCreationCommand(this);
    }
  }
}
