/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.team;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.events.TeamEventFactory.teamCreated;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.events.TeamEventFactory.teamDiscoverabilityChanged;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.events.TeamEventFactory.teamTombstoned;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.events.TeamEventFactory.teamVerified;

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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamException.TeamError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.events.TeamEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberFactory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
public class Team extends AggregateRoot<TeamIdExt, TeamEvent> {

  public static final int MAX_TEAM_MEMBERS = 10;

  // Domain Assertions
  public static final DomainAssertion<Team> showing =
      (team, runner) -> {
        if (team.discoverable) {
          runner.addException(TeamException::ofAlreadyDiscoverable);
        }
      };

  public static final DomainAssertion<Team> hiding =
      (team, runner) -> {
        if (!team.discoverable) {
          runner.addException(TeamException::ofAlreadyHidden);
        }
      };

  public static final DomainAssertion<Team> verifying =
      (team, runner) -> TeamStatus.transitioning.runWith(team.status, TeamStatus.VERIFIED, runner);

  public static final DomainAssertion<Team> assigning =
      (team, runner) -> TeamStatus.transitioning.runWith(team.status, TeamStatus.ACTIVE, runner);

  public static final DomainAssertion<Team> unAssigning =
      (team, runner) -> TeamStatus.transitioning.runWith(team.status, TeamStatus.VERIFIED, runner);

  public static final DomainAssertion<Team> tombstoning =
      (team, runner) -> {
        if (team.tombstonedAt != null) {
          runner.addException(TeamException::ofAlreadyTombstoned);
        }
      };

  @Embedded private @NotNull TeamIdExt teamId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull Space space;

  @OneToOne(mappedBy = Assignment_.TEAM, fetch = FetchType.LAZY)
  private Assignment assignment;

  @Enumerated(EnumType.STRING)
  private @NotNull TeamStatus status;

  @PastOrPresent private Instant verifiedAt;

  private boolean discoverable;

  private @NotNull @PastOrPresent Instant lastActiveAt;

  private @NotNull @PastOrPresent Instant createdAt;

  private @PastOrPresent Instant tombstonedAt;

  @OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
  private TeamMember leader;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "leader_user_id_ext"))
  private @NotNull UserIdExt leaderUserId;

  @OneToMany(mappedBy = TeamMember_.TEAM, cascade = CascadeType.PERSIST)
  private @NotNull Set<TeamMember> members;

  /** <strong>Consistency note</strong>: this should not be updated directly. */
  private @PositiveOrZero byte membersCount;

  protected Team() {}

  private Team(@Nonnull Builder builder) {
    teamId = Objects.requireNonNull(builder.teamId);
    space = Objects.requireNonNull(builder.space);
    assignment = null;
    status = Objects.requireNonNull(builder.status);
    verifiedAt = null;
    discoverable = builder.discoverable;
    lastActiveAt = Objects.requireNonNull(builder.lastActiveAt);
    createdAt = Objects.requireNonNull(builder.createdAt);
    tombstonedAt = null;
    members = new HashSet<>();
    membersCount = 0;
  }

  /**
   * <strong>Performance note</strong>: {@code leader} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull Builder newBuilder(
      @Nonnull TeamIdExt teamId, @Nonnull SpaceMember leader, @Nonnull Instant now) {
    return new Builder(teamId, leader, now);
  }

  public void verify(@Nonnull Instant now) {
    if (verifying.isGrantedFor(this, notThrowingOn(TeamError.ALREADY_VERIFIED))) {
      status = status.transitionTo(TeamStatus.VERIFIED);
      verifiedAt = now;
      raiseEvent(teamVerified(this, now));
    }
  }

  public void hide(@Nonnull Instant now) {
    if (hiding.isGrantedFor(this, notThrowingOn(TeamError.ALREADY_HIDDEN))) {
      discoverable = false;
      lastActiveAt = now;
      raiseEvent(teamDiscoverabilityChanged(this, now));
    }
  }

  public void show(@Nonnull Instant now) {
    if (showing.isGrantedFor(this, notThrowingOn(TeamError.ALREADY_DISCOVERABLE))) {
      discoverable = true;
      lastActiveAt = now;
      raiseEvent(teamDiscoverabilityChanged(this, now));
    }
  }

  /**
   * @return {@code true} iff the task was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(TeamError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      raiseEvent(teamTombstoned(this, now));
      return true;
    }
    return false;
  }

  public @Nonnull TeamIdExt getTeamId() {
    return teamId;
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public @Nullable Assignment getAssignment() {
    return assignment;
  }

  public void setAssignment(@Nonnull Assignment assignment) {
    assigning.assertFor(this);
    if (assignment.isNotActive()) {
      throw new IllegalArgumentException("Assignment must be active");
    }
    this.assignment = assignment;
    this.status = status.transitionTo(TeamStatus.ACTIVE);
  }

  public void removeAssignment() {
    if (unAssigning.isGrantedFor(this, notThrowingOn(TeamError.ALREADY_VERIFIED))) {
      this.assignment = null;
      this.status = status.transitionTo(TeamStatus.VERIFIED);
    }
  }

  public @Nonnull TeamStatus getStatus() {
    return status;
  }

  public boolean isVerified() {
    return status.isVerified();
  }

  public @Nonnull Instant getVerifiedAt() {
    return verifiedAt;
  }

  public boolean isDiscoverable() {
    return discoverable;
  }

  public void updateLastActiveAt(@Nonnull Instant instant) {
    lastActiveAt = instant;
  }

  public boolean isActive() {
    return assignment.isActive();
  }

  public boolean isRetired() {
    return assignment.isArchived();
  }

  public @Nonnull Instant getLastActiveAt() {
    return lastActiveAt;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull UserIdExt getLeaderUserId() {
    return leaderUserId;
  }

  public @Nonnull Set<TeamMember> getMembers() {
    return members;
  }

  public int getMembersCount() {
    return membersCount;
  }

  /**
   * Sets the {@code leader} of the team after creation.
   *
   * <p>This is needed to break the cyclic dependency between {@code TeamMember} (as the leader of
   * the team) and {@code Team}.
   *
   * @throws IllegalStateException if the leader has already been set
   */
  private void setLeader(@Nonnull SpaceMember spaceMember, boolean publishingConsent) {
    if (leader != null) {
      throw new IllegalStateException("Leader is already set");
    } else {
      leader = TeamMemberFactory.initializeLeader(this, spaceMember, publishingConsent, createdAt);
      leaderUserId = leader.getUserId();
      membersCount++;
    }
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), teamId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Team team)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(teamId, team.teamId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Team.class.getSimpleName() + "[", "]")
        .add("teamId=" + teamId)
        .toString();
  }

  public enum TeamLoadableField implements EntityLoadableField {
    SPACE,
    ASSIGNMENT,
    MEMBERS
  }

  public static final class Builder {

    private final TeamIdExt teamId;
    private final Space space;
    private final SpaceMember creator;
    private final Instant lastActiveAt;
    private final Instant createdAt;
    private final TeamStatus status = TeamStatus.UNVERIFIED;
    private boolean discoverable = true;
    private boolean creatorPublishingConsent = true;

    /**
     * <strong>Performance note</strong>: {@code creator} is expected to be loaded with its {@code
     * space}.
     */
    public Builder(@Nonnull TeamIdExt teamId, @Nonnull SpaceMember creator, @Nonnull Instant now) {
      this.teamId = teamId;
      this.space = creator.getSpace();
      this.creator = creator;
      this.createdAt = now;
      this.lastActiveAt = createdAt;
    }

    public Builder creatorPublishingConsent(boolean creatorPublishingConsent) {
      this.creatorPublishingConsent = creatorPublishingConsent;
      return this;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public @Nonnull Team build() {
      final Team team = new Team(this);
      team.setLeader(creator, creatorPublishingConsent);
      team.raiseEvent(teamCreated(team, team.getCreatedAt()));
      return team;
    }
  }
}
