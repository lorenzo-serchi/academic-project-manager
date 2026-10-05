/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.events.SpaceMemberEventFactory.spaceMemberCreated;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DbConstraints;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentAdvisory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentAdvisory_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.events.SpaceMemberEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_SPACE_MEMBER_USER_ID_SPACE_ID,
            columnNames = {"user_id", "space_id"}))
public class SpaceMember extends AggregateRoot<SpaceMemberIdExt, SpaceMemberEvent> {

  public static final int MAX_ACTIVE_ADVISORIES_LIMIT = 20;

  // Domain Assertions
  public static final DomainAssertion<SpaceMember> aboutChange =
      (spaceMember, runner) -> {
        // nothing about a space member stops its about from being changed
      };

  public static final DomainAssertion<SpaceMember> activeAdvisoriesLimitChange =
      (spaceMember, runner) -> {
        if (spaceMember.role != SpaceRole.ADVISOR) {
          runner.addException(SpaceMemberException::ofOnlyAdvisorsCanAdvise);
        }
      };

  public static final DomainAssertion<SpaceMember> leaving =
      (spaceMember, runner) -> {
        if (spaceMember.status.isActive()) {
          runner.addException(SpaceMemberException::ofActiveCannotLeave);
        }
        if (spaceMember.role == SpaceRole.ORGANIZER) {
          runner.addException(SpaceMemberException::ofOrganizerCannotLeave);
        }
        SpaceMemberStatus.transitioning.runWith(spaceMember.status, SpaceMemberStatus.LEFT, runner);
      };

  public static final DomainAssertion<SpaceMember> reJoining =
      (spaceMember, runner) -> {
        if (spaceMember.status.hasNotLeft())
          runner.addException(SpaceMemberException::ofHasNotLeft);
      };

  public static final DomainAssertion<SpaceMember> advising =
      (spaceMember, runner) -> {
        if (spaceMember.role != SpaceRole.ADVISOR) {
          runner.addException(SpaceMemberException::ofOnlyAdvisorsCanAdvise);
        }
        if (spaceMember.activeAdvisoriesLimit <= spaceMember.activeAdvisoriesCount) {
          runner.addException(
              SpaceMemberException.ofActiveAdvisoriesLimitTooLow(
                  spaceMember.activeAdvisoriesLimit, spaceMember.activeAdvisoriesCount));
        }
      };

  @Embedded private @NotNull SpaceMemberIdExt spaceMemberId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private Space space;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull User user;

  @Embedded private SpaceMemberAbout about;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "user_id_ext"))
  private @NotNull UserIdExt userId;

  @Enumerated(EnumType.STRING)
  private @NotNull SpaceRole role;

  @Enumerated(EnumType.STRING)
  private @NotNull SpaceMemberStatus status;

  private @NotNull @PastOrPresent Instant joinedAt;

  private @PastOrPresent Instant leftAt;

  // used only for queries (e.g., in Criteria API)
  @SuppressWarnings("unused")
  @OneToMany(mappedBy = AssignmentAdvisory_.ADVISOR)
  private Set<AssignmentAdvisory> advisories;

  @Max(value = MAX_ACTIVE_ADVISORIES_LIMIT)
  private @PositiveOrZero Integer activeAdvisoriesLimit;

  private @PositiveOrZero Integer activeAdvisoriesCount;

  // used only for queries (e.g., in Criteria API)
  @SuppressWarnings("unused")
  @OneToMany(mappedBy = TeamMember_.SPACE_MEMBER)
  private Set<TeamMember> teamMemberships;

  private @PositiveOrZero Integer teamMembershipsCount;

  protected SpaceMember() {}

  private SpaceMember(@Nonnull Builder builder) {
    spaceMemberId = Objects.requireNonNull(builder.spaceMemberId);
    space = Objects.requireNonNull(builder.space);
    user = Objects.requireNonNull(builder.user);
    about = builder.about;
    userId = Objects.requireNonNull(builder.userId);
    role = Objects.requireNonNull(builder.role);
    status = SpaceMemberStatus.INACTIVE;
    if (role == SpaceRole.ADVISOR) {
      activeAdvisoriesLimit = Objects.requireNonNull(builder.activeAdvisoriesLimit);
      activeAdvisoriesCount = 0;
    } else if (role == SpaceRole.CANDIDATE) {
      teamMembershipsCount = 0;
    }
    joinedAt = Objects.requireNonNull(builder.joinedAt);
    leftAt = null;
  }

  static @Nonnull Builder newBuilder(
      @Nonnull SpaceMemberIdExt spaceMemberId,
      @Nonnull Space space,
      @Nonnull User user,
      @Nonnull SpaceRole role,
      @Nonnull Instant now) {
    return new Builder(spaceMemberId, space, user, role, now);
  }

  public void changeAbout(@Nullable SpaceMemberAbout about) {
    aboutChange.assertFor(this);
    this.about = about;
  }

  public void changeActiveAdvisoriesLimit(int newLimit) {
    activeAdvisoriesLimitChange.assertFor(this);
    if (newLimit < this.activeAdvisoriesCount) {
      throw SpaceMemberException.ofActiveAdvisoriesLimitTooLow(
          newLimit, this.activeAdvisoriesCount);
    }
    this.activeAdvisoriesLimit = newLimit;
  }

  public void leaveSpace(@Nonnull Instant now) {
    leaving.assertFor(this);
    leftAt = now;
    status = status.transitionTo(SpaceMemberStatus.LEFT);
  }

  public void rejoinSpace() {
    reJoining.assertFor(this);
    leftAt = null;
    status = status.transitionTo(SpaceMemberStatus.INACTIVE);
  }

  public void increaseActiveAdvisoriesCount() {
    setActiveAdvisoriesCount(activeAdvisoriesCount + 1);
  }

  public void decreaseActiveAdvisoriesCount() {
    setActiveAdvisoriesCount(activeAdvisoriesCount - 1);
  }

  public void increaseTeamMembershipsCount() {
    teamMembershipsCount++;
    if (status.isNotActive()) {
      status = status.transitionTo(SpaceMemberStatus.ACTIVE);
    }
  }

  public void decreaseTeamMembershipsCount() {
    teamMembershipsCount--;
    if (teamMembershipsCount == 0) {
      status = status.transitionTo(SpaceMemberStatus.INACTIVE);
    }
  }

  public @Nullable Integer getTeamMembershipsCount() {
    return teamMembershipsCount;
  }

  public @Nonnull SpaceMemberIdExt getSpaceMemberId() {
    return spaceMemberId;
  }

  public @Nonnull User getUser() {
    return user;
  }

  public @Nonnull UserIdExt getUserId() {
    return userId;
  }

  public @Nullable SpaceMemberAbout getAbout() {
    return about;
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public void setSpace(@Nonnull Space space) {
    if (this.space == null) {
      this.space = space;
    }
  }

  public @Nonnull SpaceRole getRole() {
    return role;
  }

  public boolean isCandidate() {
    return role == SpaceRole.CANDIDATE;
  }

  public boolean isAdvisor() {
    return role == SpaceRole.ADVISOR;
  }

  public boolean isOrganizer() {
    return role == SpaceRole.ORGANIZER;
  }

  public @Nonnull SpaceMemberStatus getStatus() {
    return status;
  }

  public @Nullable Integer getActiveAdvisoriesLimit() {
    return activeAdvisoriesLimit;
  }

  public @Nullable Integer getActiveAdvisoriesCount() {
    return activeAdvisoriesCount;
  }

  private void setActiveAdvisoriesCount(int value) {
    advising.assertFor(this);
    if (value > activeAdvisoriesLimit) {
      throw SpaceMemberException.ofActiveAdvisoriesLimitReached(this, activeAdvisoriesLimit);
    }
    if (value == 0) {
      status = status.transitionTo(SpaceMemberStatus.INACTIVE);
    } else {
      status = status.transitionTo(SpaceMemberStatus.ACTIVE);
    }
    this.activeAdvisoriesCount = value;
  }

  public @Nonnull Instant getJoinedAt() {
    return joinedAt;
  }

  public @Nullable Instant getLeftAt() {
    return leftAt;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), spaceMemberId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpaceMember that)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(spaceMemberId, that.spaceMemberId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", SpaceMember.class.getSimpleName() + "[", "]")
        .add("spaceMemberId=" + spaceMemberId)
        .toString();
  }

  public enum SpaceMemberLoadableField implements EntityLoadableField {
    USER,
    SPACE
  }

  public static final class Builder {

    private final SpaceMemberIdExt spaceMemberId;
    private final Space space;
    private final User user;
    private final UserIdExt userId;
    private final SpaceRole role;
    private final Instant joinedAt;

    private Integer activeAdvisoriesLimit = 0;
    private SpaceMemberAbout about = SpaceMemberAbout.emptyAbout();

    private Builder(
        @Nonnull SpaceMemberIdExt spaceMemberId,
        @Nonnull Space space,
        @Nonnull User user,
        @Nonnull SpaceRole role,
        @Nonnull Instant now) {
      this.spaceMemberId = spaceMemberId;
      this.space = space;
      this.user = user;
      this.userId = user.getUserId();
      this.role = role;
      this.joinedAt = now;
    }

    public Builder activeAdvisoriesLimit(@Nonnull Integer activeAdvisoriesLimit) {
      this.activeAdvisoriesLimit = activeAdvisoriesLimit;
      return this;
    }

    public Builder about(@Nullable SpaceMemberAbout about) {
      this.about = about;
      return this;
    }

    public @Nonnull SpaceMember build() {
      final SpaceMember spaceMember = new SpaceMember(this);
      spaceMember.raiseEvent(spaceMemberCreated(spaceMember, spaceMember.getJoinedAt()));
      return spaceMember;
    }
  }
}
