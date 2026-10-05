/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.events.TeamMemberEventFactory.publishingConsentChanged;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.events.TeamMemberEventFactory.teamMemberCreated;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.events.TeamMemberEventFactory.teamMemberTombstoned;

import jakarta.annotation.Nonnull;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DbConstraints;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberException.TeamMemberError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.events.TeamMemberEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_TEAM_MEMBER_SPACE_MEMBER_ID_TEAM_ID,
            columnNames = {"space_member_id", "team_id"}))
public class TeamMember extends AggregateRoot<TeamMemberIdExt, TeamMemberEvent> {

  // Domain Assertions
  public static final DomainAssertion<TeamMember> consentingPublishing =
      (teamMember, runner) -> {
        if (teamMember.publishingConsent) {
          runner.addException(TeamMemberException::ofAlreadyGivenPublishingConsent);
        }
      };

  public static final DomainAssertion<TeamMember> withholdingPublishing =
      (teamMember, runner) -> {
        if (!teamMember.publishingConsent) {
          runner.addException(TeamMemberException::ofAlreadyWithheldPublishingConsent);
        }
      };

  public static final DomainAssertion<TeamMember> tombstoning =
      (teamMember, runner) -> {
        if (teamMember.tombstonedAt != null) {
          runner.addException(TeamMemberException::ofAlreadyTombstoned);
        }
        if (teamMember.isLeader()) {
          runner.addException(TeamMemberException::ofLeaderCannotLeave);
        }
      };

  @Embedded private @NotNull TeamMemberIdExt teamMemberId;

  /*  This relation is made not mandatory in order to break the cyclic dependency with Team. */
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Team team;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember spaceMember;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "user_id_ext"))
  private @NotNull UserIdExt userId;

  private boolean leader;

  private boolean publishingConsent;

  private @NotNull @PastOrPresent Instant createdAt;

  private @PastOrPresent Instant tombstonedAt;

  protected TeamMember() {}

  private TeamMember(
      @Nonnull TeamMemberIdExt teamMemberId,
      @Nonnull Team team,
      boolean leader,
      boolean publishingConsent,
      @Nonnull SpaceMember spaceMember,
      @Nonnull Instant now) {
    this.teamMemberId = Objects.requireNonNull(teamMemberId);
    this.team = Objects.requireNonNull(team);
    this.leader = leader;
    this.publishingConsent = publishingConsent;
    this.spaceMember = Objects.requireNonNull(spaceMember);
    this.userId = Objects.requireNonNull(spaceMember.getUserId());
    this.createdAt = now;
    this.tombstonedAt = null;
  }

  static @Nonnull TeamMember of(
      @Nonnull TeamMemberIdExt teamMemberId,
      @Nonnull Team team,
      @Nonnull SpaceMember spaceMember,
      boolean leader,
      boolean publishingConsent,
      @Nonnull Instant now) {
    final TeamMember teamMember =
        new TeamMember(teamMemberId, team, leader, publishingConsent, spaceMember, now);
    teamMember.raiseEvent(teamMemberCreated(teamMember, now));
    return teamMember;
  }

  public void consentToPublishing(@Nonnull Instant now) {
    if (consentingPublishing.isGrantedFor(
        this, notThrowingOn(TeamMemberError.ALREADY_GIVEN_PUBLISHING_CONSENT))) {
      this.publishingConsent = true;
      raiseEvent(publishingConsentChanged(this, now));
    }
  }

  public void witholdPublishingConsent(@Nonnull Instant now) {
    if (withholdingPublishing.isGrantedFor(
        this, notThrowingOn(TeamMemberError.ALREADY_WITHHELD_PUBLISHING_CONSENT))) {
      this.publishingConsent = false;
      raiseEvent(publishingConsentChanged(this, now));
    }
  }

  /**
   * @return {@code true} iff the team member was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(TeamMemberError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      raiseEvent(teamMemberTombstoned(this, now));
      return true;
    }
    return false;
  }

  public @Nonnull TeamMemberIdExt getTeamMemberId() {
    return teamMemberId;
  }

  public @Nonnull SpaceMember asSpaceMember() {
    return spaceMember;
  }

  public @Nonnull Team getTeam() {
    return team;
  }

  public boolean isLeader() {
    return leader;
  }

  public boolean getPublishingConsent() {
    return publishingConsent;
  }

  public @Nonnull UserIdExt getUserId() {
    return userId;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), teamMemberId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TeamMember that)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(teamMemberId, that.teamMemberId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", TeamMember.class.getSimpleName() + "[", "]")
        .add("teamMemberId=" + teamMemberId)
        .toString();
  }

  public enum TeamMemberLoadableField implements EntityLoadableField {
    TEAM,
    SPACE_MEMBER,
    SPACE_MEMBER_USER
  }
}
