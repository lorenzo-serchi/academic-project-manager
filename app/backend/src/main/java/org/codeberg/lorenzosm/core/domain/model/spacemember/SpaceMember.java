/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.spacemember;

import static org.codeberg.lorenzosm.core.domain.model.spacemember.events.SpaceMemberEventFactory.spaceMemberCreated;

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
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.events.SpaceMemberEvent;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberException;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId_;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "space_id"}))
@NamedEntityGraph(
    name = SpaceMember.WITH_USER,
    attributeNodes = @NamedAttributeNode(value = "user"))
@NamedEntityGraph(
    name = SpaceMember.WITH_USER_AND_SPACE,
    attributeNodes = {
        @NamedAttributeNode(value = "user"),
        @NamedAttributeNode(value = "space")
    })
public class SpaceMember extends AggregateRoot<SpaceMemberId, SpaceMemberEvent> {

  public static final int MAX_MAX_ADVISABLE_TASKS = 100;
  static final String WITH_USER = "graph.SpaceMember.withUser";
  static final String WITH_USER_AND_SPACE = "graph.SpaceMember.withUserAndSpace";

  @Embedded
  private @NotNull SpaceMemberId spaceMemberId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private Space space;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull User user;

  @Embedded
  private SpaceMemberAbout about;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserId_.ID, column = @Column(name = "user_id_ext"))
  private @NotNull UserId userId;

  @Enumerated(EnumType.STRING)
  private @NotNull SpaceRole role;

  @Max(value = MAX_MAX_ADVISABLE_TASKS)
  @PositiveOrZero
  private Integer maxAdvisableTasks;

  @PositiveOrZero
  private Integer activelyAdvisedTasksCount;

  @NotNull
  @PastOrPresent
  private Instant joinedAt;

  protected SpaceMember() {}

  private SpaceMember(@Nonnull Builder builder) {
    spaceMemberId = Objects.requireNonNull(builder.spaceMemberId);
    space = Objects.requireNonNull(builder.space);
    user = Objects.requireNonNull(builder.user);
    about = builder.about;
    userId = Objects.requireNonNull(builder.userId);
    role = Objects.requireNonNull(builder.role);
    if (role == SpaceRole.ADVISOR) {
      maxAdvisableTasks = Objects.requireNonNull(builder.maxAdvisableTasks);
      activelyAdvisedTasksCount = Objects.requireNonNull(builder.activelyAdvisedTasksCount);
    }
    joinedAt = Objects.requireNonNull(builder.joinedAt);
  }

  public static Builder newBuilder(
      @Nonnull SpaceMemberId spaceMemberId,
      @Nonnull Space space,
      @Nonnull User user,
      @Nonnull SpaceRole role) {
    return new Builder(spaceMemberId, space, user, role);
  }

  public void changeMaxAdvisableTasks(int newMax) {
    if (role != SpaceRole.ADVISOR) {
      throw SpaceMemberException.ofInvalidRole();
    }
    if (newMax < this.activelyAdvisedTasksCount) {
      throw SpaceMemberException.ofMaximumAdvisableTasksTooLow(
          newMax, this.activelyAdvisedTasksCount);
    }
    this.maxAdvisableTasks = newMax;
  }

  public void increaseAdvisedTasksCount() {
    final int newActivelyAdvisedTasksCount = activelyAdvisedTasksCount + 1;
    if (newActivelyAdvisedTasksCount <= maxAdvisableTasks) {
      activelyAdvisedTasksCount = newActivelyAdvisedTasksCount;
    } else {
      throw SpaceMemberException.ofMaximumAdvisableTasksTooLow(
          maxAdvisableTasks, newActivelyAdvisedTasksCount);
    }
  }

  public @Nonnull SpaceMemberId getSpaceMemberId() {
    return spaceMemberId;
  }

  public @Nonnull User getUser() {
    return user;
  }

  public @Nonnull UserId getUserId() {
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

  public @Nullable Integer getMaxAdvisableTasks() {
    return maxAdvisableTasks;
  }

  public @Nullable Integer getActivelyAdvisedTasksCount() {
    return activelyAdvisedTasksCount;
  }

  public boolean canAdvise() {
    if (role == SpaceRole.ADVISOR) {
      return maxAdvisableTasks - activelyAdvisedTasksCount > 0;
    }
    return false;
  }

  public @Nonnull Instant getJoinedAt() {
    return joinedAt;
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
  public int hashCode() {
    return Objects.hash(super.hashCode(), spaceMemberId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", SpaceMember.class.getSimpleName() + "[", "]")
        .add("spaceMemberId=" + spaceMemberId)
        .toString();
  }

  public enum LoadStrategy implements EntityLoadStrategy<SpaceMember> {
    /** Load the space member alongside its associated user. */
    LOAD_WITH_USER(WITH_USER),

    /** Load the space member alongside its associated user and space. */
    LOAD_WITH_USER_AND_SPACE(WITH_USER_AND_SPACE);

    private final String strategyId;

    LoadStrategy(@Nonnull String strategyId) {this.strategyId = strategyId;}

    @Override
    public @Nonnull String strategyId() {
      return strategyId;
    }
  }

  public static final class Builder {

    private final SpaceMemberId spaceMemberId;
    private final Space space;
    private final User user;
    private final UserId userId;
    private final SpaceRole role;
    private final Instant joinedAt;
    private final Integer activelyAdvisedTasksCount = 0;

    private Integer maxAdvisableTasks = 0;
    private SpaceMemberAbout about = SpaceMemberAbout.emptyAbout();

    private Builder(
        @Nonnull SpaceMemberId spaceMemberId,
        @Nonnull Space space,
        @Nonnull User user,
        @Nonnull SpaceRole role) {
      this.spaceMemberId = spaceMemberId;
      this.space = space;
      this.user = user;
      this.userId = user.getUserId();
      this.role = role;
      this.joinedAt = Instant.now();
    }

    public Builder maxAdvisableTasks(@Nullable Integer maxAdvisableTasks) {
      if (maxAdvisableTasks != null) {
        this.maxAdvisableTasks = maxAdvisableTasks;
      }
      return this;
    }

    public Builder about(@Nullable SpaceMemberAbout about) {
      this.about = about;
      return this;
    }

    public SpaceMember build() {
      final SpaceMember spaceMember = new SpaceMember(this);
      spaceMember.raiseEvent(
          spaceMemberCreated(
              spaceMember.spaceMemberId,
              spaceMember.space.getSpaceId(),
              spaceMember.space.getName(),
              spaceMember.role,
              spaceMember.userId
          ));
      return spaceMember;
    }
  }
}
