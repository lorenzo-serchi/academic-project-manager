/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.AssignmentException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;

@Entity
public class Assignment extends AbstractBaseEntity {

  @Embedded
  private @NotNull AssignmentId assignmentId;

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(unique = true, nullable = false, updatable = false)
  private @NotNull Team team;

  @OneToOne(mappedBy = Task_.ASSIGNMENT, optional = false)
  @JoinColumn(unique = true, nullable = false, updatable = false)
  private @NotNull Task task;

  // FIXME: [performance] unidirectional
  @ManyToMany
  @JoinTable(
      name = "assignment_advisor",
      joinColumns = @JoinColumn(name = "assignment_id_ext", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "space_member_id_ext", nullable = false))
  private @NotNull Set<SpaceMember> advisors;

  @Embedded
  @AttributeOverride(name = AssignmentProgress_.PERCENTAGE, column = @Column(name = "progress"))
  private @NotNull AssignmentProgress progress;

  private @PastOrPresent Instant endedAt;

  @Embedded
  @AttributeOverride(name = AssignmentScore_.VALUE, column = @Column(name = "score"))
  private AssignmentScore score;

  private boolean published;

  @NotNull
  @PastOrPresent
  private Instant lastActiveAt;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  protected Assignment() {}

  Assignment(
      @Nonnull AssignmentId assignmentId,
      @Nonnull Task task,
      @Nonnull Team team,
      @Nonnull Set<SpaceMember> advisors) {
    this.assignmentId = Objects.requireNonNull(assignmentId);
    this.team = Objects.requireNonNull(team);
    this.task = Objects.requireNonNull(task);
    this.advisors = Set.copyOf(advisors); // advisors can't change
    this.progress = AssignmentProgress.emptyProgress();
    this.endedAt = null;
    this.score = null;
    this.published = false;
    this.createdAt = Instant.now();
    this.lastActiveAt = Objects.requireNonNull(createdAt);
  }

  boolean updateProgress(@Nonnull AssignmentProgress progress) {
    if (hasEnded()) {
      throw AssignmentException.ofEndedAssignmentUnmodifiable();
    }
    if (this.progress.compareTo(progress) != 0) {
      this.progress = progress;
      return true;
    }
    return false;
  }

  void grade(@Nonnull AssignmentScore score) {
    if (hasEnded()) {
      throw AssignmentException.ofEndedAssignmentUnmodifiable();
    }
    this.endedAt = Instant.now();
    this.progress = AssignmentProgress.of((byte) 100);
    this.score = score;
  }

  void publish() {
    if (!hasEnded()) {
      throw AssignmentException.ofActiveAssignmentNotPublishable();
    }
    published = true;
  }

  final boolean hasEnded() {
    return endedAt != null;
  }

  @Nullable
  Instant getEndedAt() {
    return endedAt;
  }

  @Nonnull
  AssignmentId getAssignmentId() {
    return assignmentId;
  }

  @Nonnull
  Team getTeam() {
    return team;
  }

  @Nonnull
  Task getTask() {
    return task;
  }

  @Nonnull
  Set<SpaceMember> getAdvisors() {
    return advisors;
  }

  @Nonnull
  AssignmentProgress getProgress() {
    return progress;
  }

  @Nullable
  AssignmentScore getScore() {
    return score;
  }

  @Nonnull
  AssignmentScore getScoreNonNull() {
    return Objects.requireNonNull(score);
  }

  boolean isPublished() {
    return published;
  }

  @Nonnull
  Instant getLastActiveAt() {
    return lastActiveAt;
  }

  @Nonnull
  Instant getCreatedAt() {
    return createdAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Assignment that)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(assignmentId, that.assignmentId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), assignmentId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Assignment.class.getSimpleName() + "[", "]")
        .add("assignmentId=" + assignmentId)
        .toString();
  }
}
