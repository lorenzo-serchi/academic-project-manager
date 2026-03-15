/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task;

import static org.codeberg.lorenzosm.core.domain.model.task.events.TaskEventFactory.taskLabelAdded;

import io.hypersistence.utils.hibernate.type.search.PostgreSQLTSVectorType;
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
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentException;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskEvent;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId_;
import org.hibernate.annotations.Type;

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
          attributeNodes = @NamedAttributeNode(value = "team", subgraph = "teamMembers")),
      @NamedSubgraph(name = "teamMembers", attributeNodes = @NamedAttributeNode(value = "members"))
    })
@NamedEntityGraph(
    name = Task.WITH_SPACE_AND_CREATOR,
    attributeNodes = {
      @NamedAttributeNode(value = "space"),
      @NamedAttributeNode(value = "creator", subgraph = "creatorUser"),
    },
    subgraphs =
        @NamedSubgraph(name = "creatorUser", attributeNodes = @NamedAttributeNode(value = "user")))
public class Task extends AggregateRoot<TaskId, TaskEvent> {

  static final String WITH_SPACE = "graph.Task.withSpace";
  static final String WITH_SPACE_AND_LABELS = "graph.Task.withSpaceAndLabels";
  static final String WITH_SPACE_AND_CREATOR = "graph.Task.withSpaceAndCreator";
  static final String PLAN_1 = "graph.Task.plan1";
  private static final byte LABEL_COUNT_LIMIT = 10;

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

  @OneToOne(mappedBy = Assignment_.TASK, cascade = CascadeType.ALL, orphanRemoval = true)
  private Assignment assignment;

  // TODO: add a limit on the number of labels for a task
  // FIXME: [performance] unidirectional
  @ManyToMany
  @JoinTable(
      name = "task_label",
      joinColumns = @JoinColumn(name = "task_id", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "label_id", nullable = false))
  private @NotNull Set<Label> labels;

  private int labelCount;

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

  // FIXME [portability] using Hibernate-specific annotation
  @Type(PostgreSQLTSVectorType.class)
  @Column(
      name = "search_vector",
      columnDefinition = "tsvector",
      insertable = false,
      updatable = false)
  private String searchVector;

  protected Task() {}

  private Task(@Nonnull Builder builder) {
    taskId = Objects.requireNonNull(builder.taskId);
    space = Objects.requireNonNull(builder.space);
    title = Objects.requireNonNull(builder.title);
    statement = Objects.requireNonNull(builder.statement);
    drafted = builder.drafted;
    assignment = builder.assignment;
    labels = new HashSet<>(builder.labels);
    labelCount = builder.labelCount;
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

  public void addLabel(@Nonnull Label label) {
    if (labelCount == LABEL_COUNT_LIMIT) {
      throw TaskException.ofLabelLimitReached(LABEL_COUNT_LIMIT);
    }
    if (labels.contains(label)) {
      throw TaskException.ofLabelAlreadyAssigned(label.getLabelId());
    }
    labels.add(label);
    raiseEvent(taskLabelAdded(taskId, label.getLabelId()));
    labelCount++;
  }

  public void removeLabel(@Nonnull Label label) {
    if (labels.remove(label)) {
      labelCount--;
    }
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
    // FIXME: will this perform another query?
    return assignment != null;
  }

  public @Nullable Assignment getAssignment() {
    return assignment;
  }

  public void setAssignment(@Nullable Assignment assignment) {
    if (isAssigned()) {
      throw AssignmentException.ofAssignedTaskUnassignable();
    } else {
      this.assignment = assignment;
      this.drafted = false;
    }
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
     * Load the task alongside its space, creator (with user) and assignment (with assigned team and
     * members).
     */
    LOAD_PLAN_1(PLAN_1),

    /** Load the task alongside its space, creator (with user) and assignment. */
    LOAD_WITH_SPACE_AND_CREATOR(PLAN_1);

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
    private final Instant modifiedAt;
    private final Instant createdAt;
    private final SpaceMember creator;
    private final UserId creatorUserId;
    private final Assignment assignment = null;

    private Set<Label> labels = new HashSet<>();
    private int labelCount = 0;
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
      this.labelCount = labels.size();
      return this;
    }

    public Task build() {
      return new Task(this);
    }
  }
}
