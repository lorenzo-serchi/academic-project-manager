/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicTitle;

public final class TopicCreated extends TopicEvent {

  private final TopicTitle title;
  private final AssignmentIdExt assignmentId;
  private final TaskTitle taskTitle;

  public TopicCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TopicIdExt aggregateId,
      @Nonnull TopicTitle title,
      @Nonnull AssignmentIdExt assignmentId,
      @Nonnull TaskTitle taskTitle) {
    super(id, timestamp, aggregateId);
    this.title = Objects.requireNonNull(title);
    this.assignmentId = Objects.requireNonNull(assignmentId);
    this.taskTitle = Objects.requireNonNull(taskTitle);
  }

  public @Nonnull TopicTitle title() {
    return title;
  }

  public @Nonnull AssignmentIdExt assignmentId() {
    return assignmentId;
  }

  public @Nonnull TaskTitle taskTitle() {
    return taskTitle;
  }
}
