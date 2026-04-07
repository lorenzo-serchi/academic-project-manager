/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment;

import static org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEventFactory.advisorAdded;
import static org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEventFactory.advisorRemoved;
import static org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEventFactory.taskAssigned;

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
import jakarta.persistence.MapKey;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.NamedSubgraph;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEvent;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AdvisorNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentException;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId_;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Entity
@NamedEntityGraph(
    name = Assignment.WITH_TEAM,
    attributeNodes = {@NamedAttributeNode(value = "team")})
@NamedEntityGraph(
    name = Assignment.WITH_ADVISORS_AND_USERS,
    attributeNodes = @NamedAttributeNode(value = "advisors", subgraph = "advisorUser"),
    subgraphs =
        @NamedSubgraph(name = "advisorUser", attributeNodes = @NamedAttributeNode(value = "user")))
@NamedEntityGraph(
    name = Assignment.WITH_TEAM_AND_TASK_AND_ADVISORS,
    attributeNodes = {
      @NamedAttributeNode(value = "team", subgraph = "teamMembers"),
      @NamedAttributeNode(value = "task"),
      @NamedAttributeNode(value = "advisors")
    },
    subgraphs =
        @NamedSubgraph(
            name = "teamMembers",
            attributeNodes = @NamedAttributeNode(value = "members")))
@NamedEntityGraph(
    name = Assignment.WITH_TEAM_AND_SPACE,
    attributeNodes = @NamedAttributeNode(value = "team", subgraph = "teamSpace"),
    subgraphs =
        @NamedSubgraph(name = "teamSpace", attributeNodes = @NamedAttributeNode(value = "space")))
@NamedEntityGraph(name = Assignment.WITH_TASK, attributeNodes = @NamedAttributeNode(value = "task"))
public class Assignment extends AggregateRoot<AssignmentId, AssignmentEvent> {

  static final String WITH_TEAM = "graph.Assignment.withTeam";
  static final String WITH_ADVISORS_AND_USERS = "graph.Assignment.withAdvisors";
  static final String WITH_TEAM_AND_TASK_AND_ADVISORS =
      "graph.Assignment.withTeamAndTaskAndAdvisors";
  static final String WITH_TEAM_AND_SPACE = "graph.Assignment.withTeamAndSpace";
  static final String WITH_TASK = "graph.Assignment.withTask";

  @Embedded
  private @NotNull AssignmentId assignmentId;

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(unique = true, nullable = false, updatable = false)
  private @NotNull Team team;

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(unique = true, nullable = false, updatable = false)
  private @NotNull Task task;

  // TODO: [domain logic] limit the number of advisors that can be assigned
  // FIXME: [performance] unidirectional
  @ManyToMany
  @JoinTable(
      name = "assignment_advisor",
      joinColumns = @JoinColumn(name = "assignment_id_ext", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "space_member_id_ext", nullable = false))
  @MapKey(name = SpaceMember_.USER_ID)
  private @NotNull Map<UserId, SpaceMember> advisors;

  @Embedded
  @AttributeOverride(name = SpaceId_.ID, column = @Column(name = "space_id_ext"))
  private @NotNull SpaceId spaceId;

  @Embedded
  @AttributeOverride(name = AssignmentProgress_.PERCENTAGE, column = @Column(name = "progress"))
  private @NotNull AssignmentProgress progress;

  private @PastOrPresent Instant endedAt;

  @Embedded
  @AttributeOverride(name = AssignmentScore_.VALUE, column = @Column(name = "score"))
  private AssignmentScore score;

  private boolean published;

  @Embedded
  @AttributeOverride(name = RequestId_.ID, column = @Column(name = "pending_review_request_id"))
  private RequestId pendingReviewRequestId;

  @NotNull
  @PastOrPresent
  private Instant lastActiveAt;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  protected Assignment() {}

  public Assignment(
      @Nonnull SpaceId spaceId,
      @Nonnull AssignmentId assignmentId,
      @Nonnull Task task,
      @Nonnull Team team,
      @Nonnull Set<SpaceMember> advisors) {
    this.assignmentId = Objects.requireNonNull(assignmentId);
    this.team = Objects.requireNonNull(team);
    this.task = Objects.requireNonNull(task);
    this.advisors =
        advisors.stream().collect(Collectors.toMap(SpaceMember::getUserId, Function.identity()));
    this.spaceId = spaceId;
    this.progress = AssignmentProgress.emptyProgress();
    this.endedAt = null;
    this.score = null;
    this.published = false;
    this.createdAt = Instant.now();
    this.lastActiveAt = createdAt;
    raiseEvent(
        taskAssigned(
            assignmentId,
            task.getTaskId(),
            task.getTitle(),
            team.getTeamId(),
            advisors.stream().map(SpaceMember::getUserId).collect(Collectors.toSet())));
  }

  public boolean updateProgress(@Nonnull AssignmentProgress progress) {
    if (hasEnded()) {
      throw AssignmentException.ofEndedAssignmentUnmodifiable();
    }
    // allows decreasing progress
    if (this.progress.compareTo(progress) != 0) {
      this.progress = progress;
      return true;
    }
    return false;
  }

  public void grade(@Nonnull AssignmentScore score) {
    if (hasEnded()) {
      throw AssignmentException.ofEndedAssignmentUnmodifiable();
    }
    this.endedAt = Instant.now();
    this.progress = AssignmentProgress.of((byte) 100);
    this.score = score;
  }

  public void publish() {
    if (!hasEnded()) {
      throw AssignmentException.ofActiveAssignmentNotPublishable();
    }
    published = true;
  }

  public void unPublish() {
    published = false;
  }

  public void addAdvisor(@Nonnull SpaceMember advisor) {
    if (hasEnded()) {
      throw AssignmentException.ofEndedAssignmentUnmodifiable();
    }
    final UserId advisorUserId = advisor.getUserId();
    if (this.advisors.get(advisorUserId) != null) {
      throw AssignmentException.ofAdvisorAlreadyAdded(advisorUserId);
    }
    this.advisors.put(advisorUserId, advisor);
    raiseEvent(advisorAdded(assignmentId, advisorUserId));
  }

  public void removeAdvisor(@Nonnull UserId advisorUserId) {
    if (hasEnded()) {
      throw AssignmentException.ofEndedAssignmentUnmodifiable();
    }
    final SpaceMember advisor = advisors.get(advisorUserId);
    if (advisor == null) {
      throw new AdvisorNotFoundException(advisorUserId);
    }
    raiseEvent(advisorRemoved(assignmentId, advisorUserId));
  }

  public void setPendingReviewRequest(@Nonnull RequestId pendingReviewRequestId) {
    this.pendingReviewRequestId = pendingReviewRequestId;
  }

  public void removePendingReviewRequest() {
    this.pendingReviewRequestId = null;
  }

  public final boolean hasEnded() {
    return endedAt != null;
  }

  @Nullable
  public Instant getEndedAt() {
    return endedAt;
  }

  @Nonnull
  public AssignmentId getAssignmentId() {
    return assignmentId;
  }

  @Nonnull
  public Team getTeam() {
    return team;
  }

  public @Nonnull Task getTask() {
    return task;
  }

  public @Nonnull Set<SpaceMember> getAdvisors() {
    return new HashSet<>(advisors.values());
  }

  public @Nonnull SpaceId getSpaceId() {
    return spaceId;
  }

  public @Nonnull AssignmentProgress getProgress() {
    return progress;
  }

  public @Nullable AssignmentScore getScore() {
    return score;
  }

  public @Nonnull AssignmentScore getScoreNonNull() {
    return Objects.requireNonNull(score);
  }

  public boolean isPublished() {
    return published;
  }

  public @Nonnull Instant getLastActiveAt() {
    return lastActiveAt;
  }

  public @Nonnull Instant getCreatedAt() {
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

  public enum LoadStrategy implements EntityLoadStrategy<Assignment> {
    /** Load the assignment alongside the team. */
    LOAD_WITH_TEAM(WITH_TEAM),

    /** Load the assignment alongside the advisors, and corresponding users. */
    LOAD_WITH_ADVISORS_AND_USERS(WITH_ADVISORS_AND_USERS),

    /** Load the assignment alongside the team (with members), task, and advisors. */
    LOAD_WITH_TEAM_AND_TASK_AND_ADVISORS(WITH_TEAM_AND_TASK_AND_ADVISORS),

    /** Load the assignment alongside the team and space. */
    LOAD_WITH_TEAM_AND_SPACE(WITH_TEAM_AND_SPACE),

    /** Load the assignment alongside the task. */
    LOAD_WITH_TASK(WITH_TASK);

    private final String strategyId;

    LoadStrategy(@Nonnull String strategyId) {
      this.strategyId = strategyId;
    }

    @Override
    public @Nonnull String strategyId() {
      return strategyId;
    }
  }
}
