/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.project;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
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
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"title", "creator_id"}))
public class Project extends AggregateRoot<ProjectId, DomainEvent<ProjectId>> {

  @Embedded
  private @NotNull ProjectId projectId;

  @Embedded
  private @NotNull ProjectTitle title;

  @Embedded
  private ProjectDescription description;

  @Enumerated(EnumType.STRING)
  private ProjectStatus status;

  // FIXME: [performance] unidirectional (separate join table)
  @ManyToMany
  @JoinTable(
      name = "project_task",
      joinColumns = @JoinColumn(name = "project_id", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "task_id", nullable = false))
  private @NotNull Set<Task> tasks;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @ManyToOne(optional = false)
  private @NotNull User creator;

  protected Project() {}

  public Project(
      @Nonnull ProjectId projectId,
      @Nonnull ProjectTitle title,
      @Nullable ProjectDescription description,
      @Nonnull User creator) {
    this.projectId = Objects.requireNonNull(projectId);
    this.title = Objects.requireNonNull(title);
    this.description = description;
    this.status = ProjectStatus.INACTIVE;
    this.tasks = new HashSet<>();
    this.createdAt = Instant.now();
    this.creator = Objects.requireNonNull(creator);
  }

  public void changeTitle(@Nonnull ProjectTitle title) {
    this.title = title;
  }

  public void addTask(@Nonnull Task task) {
    this.tasks.add(task);
  }

  public void removeTask(@Nonnull Task task) {
    this.tasks.remove(task);
  }

  public @Nonnull ProjectId getProjectId() {
    return projectId;
  }

  public @Nonnull ProjectTitle getTitle() {
    return title;
  }

  public @Nullable ProjectDescription getDescription() {
    return description;
  }

  public @Nonnull ProjectStatus getStatus() {
    return status;
  }

  public @Nonnull Set<Task> getTasks() {
    return tasks;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull User getCreator() {
    return creator;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Project project)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(projectId, project.projectId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), projectId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Project.class.getSimpleName() + "[", "]")
        .add("projectId=" + projectId)
        .toString();
  }
}
