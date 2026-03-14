/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId_;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"space_member_id", "team_id"}))
public class TeamMember extends AbstractBaseEntity {

  @Embedded
  private @NotNull TeamMemberId teamMemberId;

  /*  This relation is made not mandatory in order to break the cyclic dependency with Team. */
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Team team;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull SpaceMember spaceMember;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserId_.ID, column = @Column(name = "user_id_ext"))
  private @NotNull UserId userId;

  private boolean leader;

  private boolean publishingConsent;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  protected TeamMember() {}

  TeamMember(
      @Nonnull TeamMemberId teamMemberId,
      @Nonnull Team team,
      boolean leader,
      boolean publishingConsent,
      @Nonnull SpaceMember spaceMember) {
    this.teamMemberId = Objects.requireNonNull(teamMemberId);
    this.team = Objects.requireNonNull(team);
    this.leader = leader;
    this.publishingConsent = publishingConsent;
    this.spaceMember = Objects.requireNonNull(spaceMember);
    this.userId = Objects.requireNonNull(spaceMember.getUserId());
    this.createdAt = Instant.now();
  }

  private TeamMember(@Nonnull TeamMember other) {
    this.teamMemberId = other.teamMemberId;
    this.team = other.team;
    this.leader = other.leader;
    this.publishingConsent = other.publishingConsent;
    this.spaceMember = other.spaceMember;
    this.userId = other.userId;
    this.createdAt = other.createdAt;
  }

  static TeamMember copyOf(TeamMember other) {
    return new TeamMember(other);
  }

  public @Nonnull TeamMemberId getTeamMemberId() {
    return teamMemberId;
  }

  /**
   * Returns the internal identifier used to reference the space member.
   *
   * <p>This allows to avoid fetching the associated space member entity whenever only its DB
   * identifier is needed.
   */
  @Nullable
  Long getSpaceMemberId() {
    return spaceMember.id();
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

  public @Nonnull UserId getUserId() {
    return userId;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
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
  public int hashCode() {
    return Objects.hash(super.hashCode(), teamMemberId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", TeamMember.class.getSimpleName() + "[", "]")
        .add("teamMemberId=" + teamMemberId)
        .toString();
  }
}
