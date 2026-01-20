/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team;

import static org.codeberg.lorenzosm.core.domain.model.team.events.TeamEventFactory.teamCreated;
import static org.codeberg.lorenzosm.core.domain.model.team.events.TeamEventFactory.teamDiscoverabilityChanged;
import static org.codeberg.lorenzosm.core.domain.model.team.events.TeamEventFactory.teamMemberCreated;
import static org.codeberg.lorenzosm.core.domain.model.team.events.TeamEventFactory.teamMemberDeleted;
import static org.codeberg.lorenzosm.core.domain.model.team.events.TeamEventFactory.teamVerified;

import jakarta.annotation.Nonnull;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKey;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.team.events.TeamEvent;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamException;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamMemberExistsException;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId_;

@Entity
@NamedEntityGraph(
    name = Team.WITH_SPACE_AND_MEMBERS,
    attributeNodes = {@NamedAttributeNode(value = "space"), @NamedAttributeNode(value = "members")})
@NamedEntityGraph(name = Team.WITH_MEMBERS, attributeNodes = @NamedAttributeNode(value = "members"))
@NamedEntityGraph(name = Team.WITH_SPACE, attributeNodes = @NamedAttributeNode(value = "space"))
public class Team extends AggregateRoot<TeamId, TeamEvent> {

  static final String WITH_SPACE_AND_MEMBERS = "graph.Team.withSpaceAndMembers";
  static final String WITH_MEMBERS = "graph.Team.withMembers";
  static final String WITH_SPACE = "graph.Team.withSpace";

  @Embedded
  private @NotNull TeamId teamId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull Space space;

  private boolean verified;

  private boolean discoverable;

  @NotNull
  @PastOrPresent
  private Instant lastActiveAt;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserId_.ID, column = @Column(name = "leader_user_id_ext"))
  private @NotNull UserId leaderUserId;

  @OneToMany(
      mappedBy = TeamMember_.TEAM,
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY)
  @MapKey(name = TeamMember_.USER_ID)
  private @NotNull Map<UserId, TeamMember> members;

  private int membersCount;

  protected Team() {}

  private Team(@Nonnull Builder builder) {
    teamId = Objects.requireNonNull(builder.teamId);
    space = Objects.requireNonNull(builder.space);
    verified = builder.verified;
    discoverable = builder.discoverable;
    lastActiveAt = Objects.requireNonNull(builder.lastActiveAt);
    createdAt = Objects.requireNonNull(builder.createdAt);
    members = new HashMap<>(builder.members);
    membersCount = builder.membersCount;
  }

  static @Nonnull Builder newBuilder(
      @Nonnull TeamId teamId, @Nonnull Space space, @Nonnull SpaceMember leader) {
    return new Builder(teamId, space, leader);
  }

  public @Nonnull TeamMember addCollaborator(
      @Nonnull SpaceMember spaceMember, boolean publishingConsent) {
    assertJoinCondition(spaceMember, publishingConsent);

    final TeamMember collaborator =
        TeamFactory.initializeCollaborator(this, publishingConsent, spaceMember);

    addMember(spaceMember.getUserId(), collaborator);

    final TeamMember copy = TeamMember.copyOf(collaborator);
    raiseEvent(teamMemberCreated(teamId, copy.getUserId()));

    return copy;
  }

  private void assertJoinCondition(@Nonnull SpaceMember spaceMember, boolean publishingConsent) {
    if (isVerified()) {
      throw TeamException.ofCannotJoinVerifiedTeam();
    }
    if (members.get(spaceMember.getUserId()) != null) {
      throw TeamMemberExistsException.ofGeneric();
    }
  }

  public void canJoin(@Nonnull SpaceMember spaceMember, boolean publishingConsent) {
    assertJoinCondition(spaceMember, publishingConsent);
  }

  private void addMember(@Nonnull UserId userId, @Nonnull TeamMember teamMember) {
    final TeamMember copy = TeamMember.copyOf(teamMember);
    members.put(userId, copy);
    lastActiveAt = Instant.now();
    membersCount++;
  }

  public void kickCollaborator(@Nonnull UserId userId) {
    if (isVerified()) {
      throw TeamException.ofCannotLeaveVerifiedTeam();
    }
    final TeamMember teamMember = members.get(userId);
    if (teamMember == null) {
      throw new TeamMemberNotFoundException();
    }
    if (teamMember.isLeader()) {
      // FIXME: determine what to do if last member and team is not verified (add to requirements)
      throw TeamException.ofLeaderCannotLeave();
    }

    final TeamMember kickedCollaborator = members.remove(userId);
    lastActiveAt = Instant.now();
    membersCount--;
    raiseEvent(teamMemberDeleted(teamId, kickedCollaborator.getUserId()));
  }

  public void verify() {
    if (!isVerified()) {
      verified = true;
      raiseEvent(teamVerified(teamId, leaderUserId));
    }
  }

  public void hide() {
    if (discoverable) {
      discoverable = false;
      lastActiveAt = Instant.now();
      raiseEvent(teamDiscoverabilityChanged(teamId, false));
    }
  }

  public void show() {
    if (!discoverable) {
      discoverable = true;
      lastActiveAt = Instant.now();
      raiseEvent(teamDiscoverabilityChanged(teamId, true));
    }
  }

  public @Nonnull TeamId getTeamId() {
    return teamId;
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  /** Implementation note: avoid overriding this method (FBC) . */
  public boolean isVerified() {
    return verified;
  }

  public boolean isDiscoverable() {
    return discoverable;
  }

  public void updateLastActiveAt(@Nonnull Instant instant) {
    lastActiveAt = instant;
  }

  public @Nonnull Instant getLastActiveAt() {
    return lastActiveAt;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  private void setLeader(@Nonnull UserId userId, @Nonnull TeamMember leader) {
    final TeamMember copy = TeamMember.copyOf(leader);
    addMember(userId, copy);
    this.leaderUserId = copy.getUserId();
  }

  public @Nonnull UserId getLeaderUserId() {
    return leaderUserId;
  }

  public @Nonnull Set<TeamMember> getMembers() {
    return members.values().stream()
        .map(TeamMember::copyOf)
        .collect(Collectors.toSet());
  }

  public int getMembersCount() {
    return membersCount;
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
  public int hashCode() {
    return Objects.hash(super.hashCode(), teamId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Team.class.getSimpleName() + "[", "]")
        .add("teamId=" + teamId)
        .toString();
  }

  public enum LoadStrategy implements EntityLoadStrategy<Team> {
    /** Load the team alongside the space and team members. */
    LOAD_WITH_SPACE_AND_MEMBERS(WITH_SPACE_AND_MEMBERS),

    /** Load the team alongside the team members. */
    LOAD_WITH_MEMBERS(WITH_MEMBERS),

    /** Load the team alongside the space. */
    LOAD_WITH_SPACE(WITH_SPACE);

    private final String strategyId;

    LoadStrategy(@Nonnull String strategyId) {this.strategyId = strategyId;}

    @Override
    public @Nonnull String strategyId() {
      return strategyId;
    }
  }

  public static final class Builder {

    private final TeamId teamId;
    private final Space space;
    private final SpaceMember creator;
    private final Map<UserId, TeamMember> members = new HashMap<>();
    private final Instant lastActiveAt;
    private final Instant createdAt;
    private final boolean verified = false;
    private final int membersCount = 0;
    private boolean discoverable = true;
    private boolean creatorPublishingConsent = true;

    public Builder(@Nonnull TeamId teamId, @Nonnull Space space, @Nonnull SpaceMember creator) {
      this.teamId = teamId;
      this.space = space;
      this.creator = creator;
      this.createdAt = Instant.now();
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

    public Team build() {
      final Team team = new Team(this);
      final TeamMember leader =
          TeamFactory.initializeLeader(team, creatorPublishingConsent, creator);
      team.raiseEvent(teamCreated(teamId, space.getSpaceId()));
      team.setLeader(creator.getUserId(), leader);
      return team;
    }
  }
}
