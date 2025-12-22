/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task;

import static org.codeberg.lorenzosm.core.domain.model.task.events.TaskEventFactory.taskAssigned;
import static org.codeberg.lorenzosm.core.domain.model.task.events.TaskEventFactory.taskEnded;
import static org.codeberg.lorenzosm.core.domain.model.task.events.TaskEventFactory.taskProgressChanged;
import static org.codeberg.lorenzosm.core.domain.model.task.events.TaskEventFactory.taskPublished;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.NamedSubgraph;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskEvent;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.AssignmentException;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId_;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"title", "space_id"}))
@NamedEntityGraph(name = Task.WITH_SPACE, attributeNodes = @NamedAttributeNode(value = "space"))
@NamedEntityGraph(
    name = Task.WITH_SPACE_AND_LABELS,
    attributeNodes = {@NamedAttributeNode(value = "space"), @NamedAttributeNode(value = "labels")})
// TODO: [performance] measure the impact of the following entity graph
@NamedEntityGraph(
    name = Task.PLAN_1,
    attributeNodes = {
      @NamedAttributeNode(value = "space"),
      @NamedAttributeNode(value = "creator", subgraph = "creatorUser"),
      @NamedAttributeNode(value = "assignment", subgraph = "taskAssignment")
    },
    subgraphs = {
      @NamedSubgraph(name = "creatorUser", attributeNodes = @NamedAttributeNode(value = "user")),
      @NamedSubgraph(
          name = "taskAssignment",
          attributeNodes = {
              @NamedAttributeNode(value = "team")
          })
    })
public class Task extends AggregateRoot<TaskId, TaskEvent> {

  static final String WITH_SPACE = "graph.Task.withSpace";
  static final String WITH_SPACE_AND_LABELS = "graph.Task.withSpaceAndLabels";
  static final String PLAN_1 = "graph.Task.plan1";

  @Embedded
  private @NotNull TaskId taskId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull Space space;

  @Embedded
  private @NotNull TaskTitle title;

  @Embedded
  private @NotNull TaskStatement statement;

  private boolean drafted;

  @OneToOne(
      fetch = FetchType.LAZY,
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  private Assignment assignment;

  // TODO: add a limit on the number of labels for a task
  // FIXME: [performance] unidirectional
  @ManyToMany
  @JoinTable(
      name = "task_label",
      joinColumns = @JoinColumn(name = "task_id", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "label_id", nullable = false))
  private @NotNull Set<Label> labels;

  @NotNull
  @PastOrPresent
  private Instant modifiedAt;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull SpaceMember creator;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserId_.ID, column = @Column(name = "creator_user_id_ext"))
  private @NotNull UserId creatorUserId;

  protected Task() {}

  private Task(@Nonnull Builder builder) {
    taskId = Objects.requireNonNull(builder.taskId);
    space = Objects.requireNonNull(builder.space);
    title = Objects.requireNonNull(builder.title);
    statement = Objects.requireNonNull(builder.statement);
    drafted = builder.drafted;
    assignment = builder.assignment;
    labels = new HashSet<>(builder.labels);
    modifiedAt = Objects.requireNonNull(builder.modifiedAt);
    createdAt = Objects.requireNonNull(builder.createdAt);
    creator = Objects.requireNonNull(builder.creator);
    creatorUserId = Objects.requireNonNull(builder.creatorUserId);
  }

  static Builder newBuilder(
      @Nonnull TaskId taskId,
      @Nonnull Space space,
      @Nonnull TaskTitle title,
      @Nonnull TaskStatement statement,
      @Nonnull SpaceMember creator) {
    return new Builder(taskId, space, title, statement, creator);
  }

  public void assignTo(@Nonnull Team team, @Nonnull Set<SpaceMember> advisors) {
    if (isAssigned()) {
      throw AssignmentException.ofAssignedTaskUnassignable();
    }
    this.assignment = TaskFactory.initializeAssignment(this, team, advisors);

    final Set<UserId> advisorUserIds =
        advisors.stream().map(SpaceMember::getUserId).collect(Collectors.toSet());
    raiseEvent(taskAssigned(taskId, team.getTeamId(), advisorUserIds));
  }

  public void changeTitle(@Nonnull TaskTitle title) {
    if (isAssigned()) {
      throw TaskException.ofAssignedTaskNotModifiable();
    }
    this.title = title;
    this.modifiedAt = Instant.now();
  }

  public void changeStatement(@Nonnull TaskStatement statement) {
    if (isAssigned()) {
      throw TaskException.ofAssignedTaskNotModifiable();
    }
    this.statement = statement;
    this.modifiedAt = Instant.now();
  }

  public void updateProgress(@Nonnull AssignmentProgress progress) {
    if (isAssigned() && assignment.updateProgress(progress)) {
      raiseEvent(taskProgressChanged(taskId, assignment.getProgress()));
    }
  }

  public void grade(@Nonnull AssignmentScore score) {
    if (isAssigned()) {
      assignment.grade(score);
      raiseEvent(taskEnded(taskId, assignment.getScoreNonNull()));
    }
  }

  public void publish() {
    if (isAssigned()) {
      assignment.publish();
      raiseEvent(taskPublished(taskId));
    }
  }

  public void addLabels(@Nonnull Set<Label> labels) {
    this.labels.addAll(labels);
  }

  public void addLabel(@Nonnull Label label) {
    labels.add(label);
  }

  public void removeLabel(@Nonnull Label label) {
    labels.remove(label);
  }

  public @Nonnull TaskId getTaskId() {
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

  public boolean isDrafted() {
    return drafted;
  }

  public final boolean isAssigned() {
    return assignment != null;
  }

  /**
   * Returns the assignment.
   *
   * @throws NullPointerException if there is no assignment.
   */
  private @Nonnull Assignment getAssignmentNotNull() {
    return Objects.requireNonNull(assignment);
  }

  /**
   * Returns the assignment id.
   *
   * @throws NullPointerException if the task is not assigned.
   */
  public @Nonnull AssignmentId getAssignmentIdNotNull() {
    return getAssignmentNotNull().getAssignmentId();
  }

  /**
   * Returns the assigned team.
   *
   * @throws NullPointerException if the task is not assigned.
   */
  public @Nonnull Team getAssignedTeamNotNull() {
    return getAssignmentNotNull().getTeam();
  }

  /**
   * Returns the advisors of the assignment.
   *
   * @throws NullPointerException if the task is not assigned.
   */
  public @Nonnull Set<SpaceMember> getAdvisorsNotNull() {
    return getAssignmentNotNull().getAdvisors();
  }

  /**
   * Returns the progress of the assignment.
   *
   * @throws NullPointerException if the task is not assigned.
   */
  public @Nonnull AssignmentProgress getProgressNotNull() {
    return getAssignmentNotNull().getProgress();
  }

  /**
   * Returns the end date of the assignment.
   *
   * @throws NullPointerException if the task is not assigned.
   */
  public @Nullable Instant getEndedAtNotNull() {
    return getAssignmentNotNull().getEndedAt();
  }

  /**
   * Returns the score given to the assignment.
   *
   * @throws NullPointerException if the task is not assigned.
   */
  public @Nullable AssignmentScore getScore() {
    return getAssignmentNotNull().getScore();
  }

  public boolean isPublished() {
    if (isAssigned()) {
      return assignment.isPublished();
    }
    return false;
  }

  /**
   * Returns the last active date of the assignment.
   *
   * @throws NullPointerException if the task is not assigned.
   */
  public @Nonnull Instant getLastActiveAtNotNull() {
    return getAssignmentNotNull().getLastActiveAt();
  }

  /**
   * Returns the assigned at date.
   *
   * @throws NullPointerException if the task is not assigned.
   */
  public @Nonnull Instant getAssignedAtNotNull() {
    return getAssignmentNotNull().getCreatedAt();
  }

  public @Nonnull Set<Label> getLabels() {
    return Set.copyOf(labels);
  }

  public @Nonnull Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull SpaceMember getCreator() {
    return creator;
  }

  public @Nonnull UserId getCreatorUserId() {
    return creatorUserId;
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
  public int hashCode() {
    return Objects.hash(super.hashCode(), taskId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Task.class.getSimpleName() + "[", "]")
        .add("taskId=" + taskId)
        .toString();
  }

  public enum LoadStrategy implements EntityLoadStrategy<Task> {
    /** Load the task alongside its space. */
    LOAD_WITH_SPACE(WITH_SPACE),

    /** Load the task alongside its space and assigned labels. */
    LOAD_WITH_SPACE_AND_LABELS(WITH_SPACE_AND_LABELS),

    /**
     * Load the task alongside its space, creator (with user) and assignment (with assigned team
     * and team leader).
     */
    LOAD_PLAN_1(PLAN_1);

    private final String strategyId;

    LoadStrategy(@Nonnull String strategyId) {
      this.strategyId = strategyId;
    }

    @Override
    public @Nonnull String strategyId() {
      return strategyId;
    }
  }

  public static final class Builder {

    private final TaskId taskId;
    private final Space space;
    private final TaskTitle title;
    private final TaskStatement statement;
    private final Assignment assignment;
    private final Instant modifiedAt;
    private final Instant createdAt;
    private final SpaceMember creator;
    private final UserId creatorUserId;

    private Set<Label> labels = new HashSet<>();
    private boolean drafted = false;

    private Builder(
        @Nonnull TaskId taskId,
        @Nonnull Space space,
        @Nonnull TaskTitle title,
        @Nonnull TaskStatement statement,
        @Nonnull SpaceMember creator) {
      this.taskId = taskId;
      this.space = space;
      this.title = title;
      this.statement = statement;
      this.assignment = null;
      this.creator = creator;
      this.creatorUserId = creator.getUserId();
      this.createdAt = Instant.now();
      this.modifiedAt = this.createdAt;
    }

    public Builder drafted(boolean drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder labels(@Nonnull Set<Label> labels) {
      this.labels = labels;
      return this;
    }

    public Task build() {
      return new Task(this);
    }
  }
}
