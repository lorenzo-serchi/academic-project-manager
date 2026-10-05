/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.task;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events.TaskEventFactory.taskCreated;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events.TaskEventFactory.taskDrafted;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events.TaskEventFactory.taskLabelAssigned;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events.TaskEventFactory.taskLabelRemoved;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events.TaskEventFactory.taskUnDrafted;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DbConstraints;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.SearchVector;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.common.util.MathUtil;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskException.TaskError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events.TaskEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_TASK_TITLE_SPACE_ID,
            columnNames = {"title", "space_id"}))
public class Task extends AggregateRoot<TaskIdExt, TaskEvent> {

  public static final int MAX_LABELS = 10;

  // Domain Assertions
  public static final DomainAssertion<Task> titleChange =
      (task, runner) -> {
        if (task.status.isAssigned()) {
          runner.addException(TaskException::ofTitleNotChangeableForAssignedTask);
        }
      };

  public static final DomainAssertion<Task> statementChange =
      (task, runner) -> {
        if (task.status.isAssigned()) {
          runner.addException(TaskException::ofStatementNotChangeableForAssignedTask);
        }
      };

  public static final DomainAssertion<Task> drafting =
      (task, runner) -> {
        if (task.status.isDrafted()) {
          runner.addException(TaskException::ofAlreadyDrafted);
        }
        if (task.status.isAssigned()) {
          runner.addException(TaskException::ofDraftedStatusNotChangeableForAssignedTask);
        }
        if (task.creator.getRole() != SpaceRole.ORGANIZER) {
          runner.addException(TaskException::ofNonDraftedTaskCreatableOnlyByOrganizer);
        }
      };

  public static final DomainAssertion<Task> unDrafting =
      (task, runner) -> {
        TaskStatus.transitioning.runWith(task.status, TaskStatus.AVAILABLE, runner);
        if (task.status.isNotDrafted()) {
          runner.addException(TaskException::ofAlreadyUndrafted);
        }
        if (task.creator.getRole() != SpaceRole.ORGANIZER) {
          runner.addException(TaskException::ofNonDraftedTaskCreatableOnlyByOrganizer);
        }
      };

  public static final DomainAssertion<Task> labelAddition =
      (label, runner) -> {
        if (label.labelsCount == MAX_LABELS) {
          runner.addException(TaskException.ofLabelsLimitReached(MAX_LABELS));
        }
      };

  public static final DomainAssertion<Task> labelRemoval =
      (task, runner) -> {
        // nothing about a task stops labels from being removed
      };

  public static final DomainAssertion<Task> tombstoning =
      (task, runner) -> {
        if (task.tombstonedAt != null) {
          runner.addException(TaskException::ofAlreadyTombstoned);
        }
      };

  public static final DomainAssertion<Task> assigning =
      (task, runner) -> TaskStatus.transitioning.runWith(task.status, TaskStatus.ASSIGNED, runner);

  public static final DomainAssertion<Task> unAssigning =
      (task, runner) -> TaskStatus.transitioning.runWith(task.status, TaskStatus.DRAFTED, runner);

  @Embedded private @NotNull TaskIdExt taskId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull Space space;

  @Embedded private @NotNull TaskTitle title;

  @Embedded private @NotNull TaskStatement statement;

  @Enumerated(EnumType.STRING)
  private @NotNull TaskStatus status;

  @OneToOne(mappedBy = Assignment_.TASK, cascade = CascadeType.ALL, orphanRemoval = true)
  private Assignment assignment;

  private @PastOrPresent Instant modifiedAt;

  private @NotNull @PastOrPresent Instant createdAt;

  private @PastOrPresent Instant tombstonedAt;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull SpaceMember creator;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "creator_user_id_ext"))
  private @NotNull UserIdExt creatorUserId;

  @OneToMany(mappedBy = TaskLabelAssignment_.TASK, cascade = CascadeType.PERSIST)
  private @NotNull Set<TaskLabelAssignment> labelAssignments;

  /** <strong>Consistency note</strong>: this should not be updated directly. */
  private @PositiveOrZero byte labelsCount;

  /** <strong>Consistency note</strong>: this should not be updated directly. */
  private @PositiveOrZero short pendingRequestsCount;

  @Embedded private SearchVector searchVector;

  protected Task() {}

  /**
   * <strong>Performance note</strong>: {@code builder.creator} is expected to be loaded with its
   * {@code space}.
   */
  private Task(@Nonnull Builder builder) {
    taskId = Objects.requireNonNull(builder.taskId);
    title = Objects.requireNonNull(builder.title);
    statement = Objects.requireNonNull(builder.statement);
    status = builder.status;
    assignment = null;
    modifiedAt = null;
    createdAt = Objects.requireNonNull(builder.createdAt);
    tombstonedAt = null;
    creator = Objects.requireNonNull(builder.creator);
    space = creator.getSpace();
    creatorUserId = Objects.requireNonNull(builder.creatorUserId);
    labelAssignments = new HashSet<>();
    labelsCount = 0;
    pendingRequestsCount = 0;
  }

  /**
   * <strong>Performance note</strong>: {@code creator} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull Builder newBuilder(
      @Nonnull TaskIdExt taskId,
      @Nonnull TaskTitle title,
      @Nonnull TaskStatement statement,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return new Builder(taskId, title, statement, creator, now);
  }

  public void changeTitle(@Nonnull TaskTitle updatedTitle, @Nonnull Instant now) {
    titleChange.assertFor(this);
    if (!title.equals(updatedTitle)) {
      title = updatedTitle;
      modifiedAt = now;
    }
  }

  public void changeStatement(@Nonnull TaskStatement updatedStatement, @Nonnull Instant now) {
    statementChange.assertFor(this);
    if (!statement.equals(updatedStatement)) {
      statement = updatedStatement;
      modifiedAt = now;
    }
  }

  public void draft() {
    if (drafting.isGrantedFor(this, notThrowingOn(TaskError.ALREADY_DRAFTED))) {
      final TaskStatus prevStatus = status;
      status = status.transitionTo(TaskStatus.DRAFTED);
      raiseEvent(taskDrafted(this, prevStatus));
    }
  }

  public void unDraft() {
    if (unDrafting.isGrantedFor(this, notThrowingOn(TaskError.ALREADY_UNDRAFTED))) {
      status = status.transitionTo(TaskStatus.AVAILABLE);
      raiseEvent(taskUnDrafted(this, status));
    }
  }

  /**
   * <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded.
   *   <li>{@code label} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public @Nonnull TaskLabelAssignment addLabel(@Nonnull Label label, @Nonnull Instant now) {
    final TaskLabelAssignment taskLabelAssignment = doAddLabel(label);
    raiseEvent(taskLabelAssigned(taskLabelAssignment, now));
    return taskLabelAssignment;
  }

  /** <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}. */
  public void removeLabel(@Nonnull Label label, @Nonnull Instant now) {
    labelRemoval.assertFor(this);
    raiseEvent(taskLabelRemoved(this, label, now));
  }

  /**
   * @return {@code true} iff the task was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(TaskError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      return true;
    }
    return false;
  }

  public void changePendingRequestsCount(byte count) {
    pendingRequestsCount = count;
  }

  public @Nonnull TaskIdExt getTaskId() {
    return taskId;
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public @Nonnull TaskTitle getTitle() {
    return title;
  }

  public @Nonnull TaskStatement getStatement() {
    return statement;
  }

  public @Nonnull TaskStatus getStatus() {
    return status;
  }

  public boolean isDrafted() {
    return status.isDrafted();
  }

  public boolean isAvailable() {
    return status.isAvailable();
  }

  public boolean isRequested() {
    return pendingRequestsCount > 0;
  }

  public boolean isAssigned() {
    return status.isAssigned();
  }

  public @Nullable Assignment getAssignment() {
    return assignment;
  }

  public void setAssignment(@Nonnull Assignment assignment) {
    assigning.assertFor(this);
    this.assignment = assignment;
    this.status = status.transitionTo(TaskStatus.ASSIGNED);
  }

  public void removeAssignment() {
    unAssigning.assertFor(this);
    this.assignment = null;
    this.status = status.transitionTo(TaskStatus.DRAFTED);
  }

  /**
   * <strong>Performance note</strong>: {@code labelAssignments} are expected to be loaded with
   * their {@code label}.
   */
  public @Nonnull Set<Label> getLabels() {
    return labelAssignments.stream().map(TaskLabelAssignment::getLabel).collect(Collectors.toSet());
  }

  /**
   * Sets the {@code labels} of the task in an all-or-nothing fashion.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded.
   *   <li>{@code labels} are expected to be loaded with their {@code space}.
   * </ul>
   *
   * @throws TaskException if any of the {@code labels} could not be added.
   */
  private void setLabels(@Nonnull Set<Label> labels) {
    labelAssignments = labels.stream().map(this::doAddLabel).collect(Collectors.toSet());
    labelsCount = MathUtil.toByteExact(labelAssignments.size());
  }

  public @Nullable Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull SpaceMember getCreator() {
    return creator;
  }

  public @Nonnull UserIdExt getCreatorUserId() {
    return creatorUserId;
  }

  public short getPendingRequestsCount() {
    return pendingRequestsCount;
  }

  /**
   * <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded.
   *   <li>{@code label} is expected to be loaded with its {@code space}.
   * </ul>
   *
   * @throws TaskException if the label cannot be added
   */
  private @Nonnull TaskLabelAssignment doAddLabel(@Nonnull Label label) {
    labelAddition.assertFor(this);
    if (!space.equals(label.getSpace())) {
      throw TaskException.ofLabelAndTaskBelongToDifferentSpaces();
    }
    return new TaskLabelAssignment(this, label);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), taskId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Task task)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(taskId, task.taskId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Task.class.getSimpleName() + "[", "]")
        .add("taskId=" + taskId)
        .toString();
  }

  public enum TaskLoadableField implements EntityLoadableField {
    LABELS,
    SPACE,
    CREATOR,
    CREATOR_USER,
    ASSIGNMENT,
    ASSIGNMENT_TEAM
  }

  public static final class Builder {

    private final TaskIdExt taskId;
    private final TaskTitle title;
    private final TaskStatement statement;
    private final Instant createdAt;
    private final SpaceMember creator;
    private final UserIdExt creatorUserId;
    private Set<Label> labels = new HashSet<>();
    private TaskStatus status = TaskStatus.DRAFTED;

    /**
     * <strong>Performance note</strong>: {@code creator} is expected to be loaded with its {@code
     * space}.
     */
    private Builder(
        @Nonnull TaskIdExt taskId,
        @Nonnull TaskTitle title,
        @Nonnull TaskStatement statement,
        @Nonnull SpaceMember creator,
        @Nonnull Instant now) {
      this.taskId = taskId;
      this.title = title;
      this.statement = statement;
      this.creator = creator;
      this.creatorUserId = creator.getUserId();
      this.createdAt = now;
    }

    public Builder drafted(boolean drafted) {
      this.status = drafted ? TaskStatus.DRAFTED : TaskStatus.AVAILABLE;
      return this;
    }

    /**
     * Adds the {@code labels} to the topic in an all-or-nothing fashion. If any label could not be
     * added, then none are.
     *
     * <p><strong>Performance note</strong>: {@code labels} are expected to be loaded with their
     * {@code space}.
     */
    public Builder labels(@Nonnull Set<Label> labels) {
      this.labels = labels;
      return this;
    }

    public @Nonnull Task build() {
      final Task task = new Task(this);
      task.setLabels(labels);
      task.raiseEvent(taskCreated(task));
      return task;
    }
  }
}
