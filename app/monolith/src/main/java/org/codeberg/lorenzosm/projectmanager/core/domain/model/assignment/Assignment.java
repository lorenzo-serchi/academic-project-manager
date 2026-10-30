/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEventFactory.advisorAdded;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEventFactory.advisorRemoved;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEventFactory.assignmentCreated;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEventFactory.assignmentProgressChanged;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEventFactory.assignmentPublishedStatusChanged;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEventFactory.assignmentScoreChanged;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEventFactory.assignmentTombstoned;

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
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DbConstraints;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.common.util.MathUtil;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentException.AssignmentError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;

@Entity
@Table(
    uniqueConstraints = {
      @UniqueConstraint(name = DbConstraints.UQ_ASSIGNMENT_TEAM_ID, columnNames = "team_id"),
      @UniqueConstraint(name = DbConstraints.UQ_ASSIGNMENT_TASK_ID, columnNames = "task_id")
    })
public class Assignment extends AggregateRoot<AssignmentIdExt, AssignmentEvent> {

  public static final int MAX_ADVISORS = 10;
  // TODO [feature] add MAX_TOPICS, MAX_RESOURCES_SIZE (i.e., max total size of all resources
  //  allowed for an assignment)

  // Domain Assertions
  public static final DomainAssertion<Assignment> progressChange =
      (assignment, runner) -> {
        if (assignment.status.isArchived()) {
          runner.addException(AssignmentException::ofCannotChangeProgressOfArchivedAssignment);
        }
      };

  public static final DomainAssertion<Assignment> scoreChange =
      (assignment, runner) -> {
        // nothing about an assignment stops its score from being changed
      };

  public static final DomainAssertion<Assignment> publishing =
      (assignment, runner) ->
          AssignmentStatus.transitioning.runWith(
              assignment.status, AssignmentStatus.PUBLISHED, runner);

  public static final DomainAssertion<Assignment> unpublishing =
      (assignment, runner) ->
          AssignmentStatus.transitioning.runWith(
              assignment.status, AssignmentStatus.ARCHIVED, runner);

  public static final DomainAssertion<Assignment> tombstoning =
      (assignment, runner) -> {
        if (assignment.tombstonedAt != null) {
          runner.addException(AssignmentException::ofAlreadyTombstoned);
        }
      };

  public static final DomainAssertion<Assignment> advisorsAddition =
      (assignment, runner) -> {
        if (assignment.status.isArchived()) {
          runner.addException(AssignmentException::ofCannotChangeAdvisorsOfArchivedAssignment);
        }
        if (assignment.advisorsCount == MAX_ADVISORS) {
          runner.addException(() -> AssignmentException.ofAdvisorsLimitReached(MAX_ADVISORS));
        }
      };

  public static final DomainAssertion<Assignment> advisorsRemoval =
      (assignment, runner) -> {
        if (assignment.status.isArchived()) {
          runner.addException(AssignmentException::ofCannotChangeAdvisorsOfArchivedAssignment);
        }
      };

  @Embedded private @NotNull AssignmentIdExt assignmentId;

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull Team team;

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull Task task;

  @OneToMany(mappedBy = AssignmentAdvisory_.ASSIGNMENT, cascade = CascadeType.PERSIST)
  private @NotNull Set<AssignmentAdvisory> advisories;

  /** <strong>Consistency note</strong>: this should not be updated directly. */
  private @PositiveOrZero byte advisorsCount;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Space space;

  @Embedded
  @AttributeOverride(name = AssignmentProgress_.PERCENTAGE, column = @Column(name = "progress"))
  private @NotNull AssignmentProgress progress;

  private @PastOrPresent Instant endedAt;

  @Embedded
  @AttributeOverride(name = AssignmentScore_.VALUE, column = @Column(name = "score"))
  private AssignmentScore score;

  @Enumerated(EnumType.STRING)
  private @NotNull AssignmentStatus status;

  @Embedded
  @AttributeOverride(name = RequestIdExt_.ID, column = @Column(name = "pending_review_request_id"))
  private RequestIdExt pendingReviewRequestId;

  private @NotNull @PastOrPresent Instant lastActiveAt;

  // FIXME [maintainability] this field (and other 'audit' fields, such as 'tombstonedAt') could be
  //  placed in a base class
  private @NotNull @PastOrPresent Instant createdAt;

  private @PastOrPresent Instant tombstonedAt;

  // TODO [feature] add an AssignmentInboxPreferences (that overrides global & space ones). Don't
  //  add it to this entity, but have it reference it.

  protected Assignment() {}

  /**
   * <strong>Performance note</strong>: {@code task} is expected to be loaded with its {@code
   * space}.
   */
  private Assignment(
      @Nonnull AssignmentIdExt assignmentId,
      @Nonnull Task task,
      @Nonnull Team team,
      @Nonnull Instant now) {
    this.assignmentId = Objects.requireNonNull(assignmentId);
    this.team = Objects.requireNonNull(team);
    this.task = Objects.requireNonNull(task);
    this.space = task.getSpace();
    this.progress = AssignmentProgress.emptyProgress();
    this.endedAt = null;
    this.score = null;
    this.status = AssignmentStatus.ACTIVE;
    this.createdAt = now;
    this.lastActiveAt = createdAt;
    this.tombstonedAt = null;
    this.advisories = new HashSet<>();
    this.advisorsCount = 0;
  }

  // TODO [feature] implement ability to 'reactivate' an archived (graded) assignment

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>{@code advisors} are expected to be loaded with their {@code space}.
   * </ul>
   */
  static @Nonnull Assignment of(
      @Nonnull AssignmentIdExt assignmentId,
      @Nonnull Task task,
      @Nonnull Team team,
      @Nonnull Set<SpaceMember> advisors,
      @Nonnull Instant now) {
    final Assignment assignment = new Assignment(assignmentId, task, team, now);
    assignment.setAdvisors(advisors);
    assignment.raiseEvent(assignmentCreated(assignment, now));
    return assignment;
  }

  public void changeProgress(@Nonnull AssignmentProgress updatedProgress, @Nonnull Instant now) {
    progressChange.assertFor(this);
    if (Objects.equals(this.progress, updatedProgress)) {
      progress = updatedProgress;
      raiseEvent(assignmentProgressChanged(this, now));
    }
  }

  public void changeScore(@Nonnull AssignmentScore updatedScore, @Nonnull Instant now) {
    scoreChange.assertFor(this);
    if (!Objects.equals(score, updatedScore)) {
      if (score == null) {
        endedAt = now;
        progress = AssignmentProgress.of((byte) 100);
        raiseEvent(assignmentScoreChanged(this, endedAt));
      } else {
        score = Objects.requireNonNull(updatedScore);
        raiseEvent(assignmentScoreChanged(this, now));
      }
    }
  }

  public void publish(@Nonnull Instant now) {
    if (publishing.isGrantedFor(this, notThrowingOn(AssignmentError.ALREADY_PUBLISHED))) {
      status = status.transitionTo(AssignmentStatus.PUBLISHED);
      raiseEvent(assignmentPublishedStatusChanged(this, now));
    }
  }

  public void unPublish(@Nonnull Instant now) {
    if (unpublishing.isGrantedFor(this, notThrowingOn(AssignmentError.ALREADY_ARCHIVED))) {
      status = status.transitionTo(AssignmentStatus.ARCHIVED);
      raiseEvent(assignmentPublishedStatusChanged(this, now));
    }
  }

  /**
   * <strong>Consistency note</strong>: the client is expected to update {@code advisorsCount}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded.
   *   <li>{@code advisor} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public @Nonnull AssignmentAdvisory addAdvisor(
      @Nonnull SpaceMember advisor, @Nonnull Instant now) {
    advisorsAddition.assertFor(this);
    if (!space.equals(advisor.getSpace())) {
      throw AssignmentException.ofAssignmentAndAdvisorHaveDifferentSpace();
    }
    final AssignmentAdvisory advisory = doAddAdvisor(advisor);
    raiseEvent(advisorAdded(this, advisor, now));
    return advisory;
  }

  /** <strong>Consistency note</strong>: the client is expected to update {@code advisorsCount}. */
  public void removeAdvisor(@Nonnull SpaceMember advisor, @Nonnull Instant now) {
    advisorsRemoval.assertFor(this);
    raiseEvent(advisorRemoved(this, advisor, now));
  }

  public void setPendingReviewRequest(@Nonnull RequestIdExt pendingReviewRequestId) {
    this.pendingReviewRequestId = pendingReviewRequestId;
  }

  public void removePendingReviewRequest() {
    this.pendingReviewRequestId = null;
  }

  /**
   * @return {@code true} iff the assignment was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(AssignmentError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      raiseEvent(assignmentTombstoned(this, tombstonedAt));
      return true;
    }
    return false;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code team} is expected to be loaded with its {@code members} (and their {@code
   *       spaceMember}).
   *   <li>{@code advisories} is expected to be loaded with its {@code advisor}.
   *   <li>{@code space} is expected to be loaded with its {@code organizer}.
   * </ul>
   */
  public @Nonnull Set<SpaceMember> getParticipants() {
    return Stream.of(
            team.getMembers().stream().map(TeamMember::asSpaceMember).collect(Collectors.toSet()),
            advisories.stream().map(AssignmentAdvisory::getAdvisor).collect(Collectors.toSet()),
            Set.of(space.getOrganizer()))
        .flatMap(Set::stream)
        .collect(Collectors.toSet());
  }

  public @Nullable Instant getEndedAt() {
    return endedAt;
  }

  public @Nonnull AssignmentIdExt getAssignmentId() {
    return assignmentId;
  }

  public @Nonnull Team getTeam() {
    return team;
  }

  public @Nonnull Task getTask() {
    return task;
  }

  /**
   * <strong>Performance note</strong>: {@code advisories} is expected to be loaded with its {@code
   * advisor}.
   */
  public @Nonnull Set<SpaceMember> getAdvisors() {
    return Set.copyOf(
        advisories.stream().map(AssignmentAdvisory::getAdvisor).collect(Collectors.toSet()));
  }

  /**
   * Sets the {@code adivors} of the assignment in an all-or-nothing fashion.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded.
   *   <li>{@code advisors} are expected to be loaded with their {@code space}.
   * </ul>
   *
   * @throws AssignmentException if any of the {@code advisors} could not be added.
   */
  private void setAdvisors(@Nonnull Set<SpaceMember> advisors) {
    advisories = advisors.stream().map(this::doAddAdvisor).collect(Collectors.toSet());
    advisorsCount = MathUtil.toByteExact(advisories.size());
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public @Nonnull AssignmentProgress getProgress() {
    return progress;
  }

  public @Nullable AssignmentScore getScore() {
    return score;
  }

  public @Nonnull AssignmentScore getScoreNonNull() {
    if (score == null) {
      throw new NoSuchElementException("Assignment score not set");
    }
    return score;
  }

  public @Nonnull AssignmentStatus getStatus() {
    return status;
  }

  public boolean isActive() {
    return status.isActive();
  }

  public boolean isNotActive() {
    return !status.isActive();
  }

  public boolean isArchived() {
    return status.isArchived();
  }

  public boolean isPublished() {
    return status.isPublished();
  }

  public @Nonnull Instant getLastActiveAt() {
    return lastActiveAt;
  }

  public void setLastActiveAt(@Nonnull Instant lastActiveAt) {
    this.lastActiveAt = lastActiveAt;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded.
   *   <li>{@code advisor} is expected to be loaded with its {@code space}.
   * </ul>
   */
  private @Nonnull AssignmentAdvisory doAddAdvisor(@Nonnull SpaceMember advisor) {
    advisorsAddition.assertFor(this);
    if (!space.equals(advisor.getSpace())) {
      throw AssignmentException.ofAssignmentAndAdvisorHaveDifferentSpace();
    }
    return new AssignmentAdvisory(this, advisor);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), assignmentId);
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
  public String toString() {
    return new StringJoiner(", ", Assignment.class.getSimpleName() + "[", "]")
        .add("assignmentId=" + assignmentId)
        .toString();
  }

  public enum AssignmentLoadableField implements EntityLoadableField {
    TEAM,
    TASK,
    TASK_CREATOR,
    ADVISORS,
    ADVISOR_USER,
    SPACE
  }
}
