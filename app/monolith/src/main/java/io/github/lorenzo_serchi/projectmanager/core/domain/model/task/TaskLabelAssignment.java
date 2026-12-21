/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import java.util.NoSuchElementException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment.TaskLabelAssignmentId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment_.TaskLabelAssignmentId_;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_TASK_LABEL_ASSIGNMENT_TASK_ID_LABEL_ID,
            columnNames = {"task_id", "label_id"}))
public class TaskLabelAssignment implements BaseEntity<TaskLabelAssignmentId> {

  @EmbeddedId private @NotNull TaskLabelAssignmentId taskLabelAssignmentId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "task_id")
  @MapsId(TaskLabelAssignmentId_.TASK_ID)
  private @NotNull Task task;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "label_id")
  @MapsId(TaskLabelAssignmentId_.LABEL_ID)
  private @NotNull Label label;

  protected TaskLabelAssignment() {}

  public TaskLabelAssignment(@Nonnull Task task, @Nonnull Label label) {
    this.task = Objects.requireNonNull(task);
    this.label = Objects.requireNonNull(label);
    this.taskLabelAssignmentId = new TaskLabelAssignmentId(task.getId(), label.getId());
  }

  public @Nonnull Task getTask() {
    return task;
  }

  public @Nonnull Label getLabel() {
    return label;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), taskLabelAssignmentId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TaskLabelAssignment that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(taskLabelAssignmentId, that.taskLabelAssignmentId);
  }

  @Override
  public @Nullable TaskLabelAssignmentId getId() {
    return taskLabelAssignmentId;
  }

  @Override
  public @Nonnull TaskLabelAssignmentId getIdNonNull() {
    if (taskLabelAssignmentId == null) {
      throw new NoSuchElementException("Task label assignment identifier not set");
    }
    return taskLabelAssignmentId;
  }

  @Embeddable
  public record TaskLabelAssignmentId(
      // the ids are potentially null at creation, before either Resource or Label are persisted
      @Column(name = "task_id", nullable = false, insertable = false, updatable = false) @Nullable
          Long taskId,
      @Column(name = "label_id", nullable = false, insertable = false, updatable = false) @Nullable
          Long labelId) {}
}
