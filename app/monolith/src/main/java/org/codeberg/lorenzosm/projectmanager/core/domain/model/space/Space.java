/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.space;

import static java.util.stream.Collectors.toMap;
import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceDescription.emptyDescription;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.space.events.SpaceEventFactory.spaceCreated;

import jakarta.annotation.Nonnull;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.MapKey;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Function;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DbConstraints;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.SearchVector;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.events.SpaceEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.exceptions.SpaceException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.exceptions.SpaceException.SpaceError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberFactory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatistic;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatistic_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatistic_.SpaceStatisticId_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatistics;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
@Table(
    uniqueConstraints = @UniqueConstraint(name = DbConstraints.UQ_SPACE_NAME, columnNames = "name"))
public class Space extends AggregateRoot<SpaceIdExt, SpaceEvent> {

  public static final int MAX_ANNOUNCEMENTS = 200;
  public static final int MAX_LABELS = 50;
  public static final int MAX_SPACE_MEMBERS = 1000;
  public static final int MAX_FAQS = 50;
  public static final int MAX_TASKS = 200;
  public static final int MAX_TEAMS = 200;
  public static final int MAX_ASSIGNMENTS = MAX_TASKS;

  // Domain Assertions
  public static final DomainAssertion<Space> candidatePasswordChange =
      (space, runner) -> {
        // nothing about a space stops its candidate password from being changed
      };

  public static final DomainAssertion<Space> advisorPasswordChange =
      (space, runner) -> {
        // nothing about a space stops its advisor password from being changed
      };

  public static final DomainAssertion<Space> nameChange =
      (space, runner) -> {
        // nothing about a space stops its name from being changed
      };

  public static final DomainAssertion<Space> descriptionChange =
      (space, runner) -> {
        // nothing about a space stops its description from being changed
      };

  public static final DomainAssertion<Space> locking =
      (space, runner) -> {
        if (space.locked) {
          runner.addException(SpaceException::ofAlreadyLocked);
        }
      };

  public static final DomainAssertion<Space> unLocking =
      (space, runner) -> {
        if (!space.locked) {
          runner.addException(SpaceException::ofAlreadyUnlocked);
        }
      };

  public static final DomainAssertion<Space> showing =
      (space, runner) -> {
        if (space.discoverable) {
          runner.addException(SpaceException::ofAlreadyDiscoverable);
        }
      };

  public static final DomainAssertion<Space> hiding =
      (space, runner) -> {
        if (!space.discoverable) {
          runner.addException(SpaceException::ofAlreadyHidden);
        }
      };

  public static final DomainAssertion<Space> tombstoning =
      (space, runner) -> {
        if (space.tombstonedAt != null) {
          runner.addException(SpaceException::ofAlreadyTombstoned);
        }
      };

  @Embedded private @NotNull SpaceIdExt spaceId;

  @Embedded private @NotNull SpaceName name;

  @Embedded private @NotNull SpaceDescription description;

  private boolean locked;

  private boolean discoverable;

  private @NotBlank String candidatePasswordHash;

  private @NotBlank String advisorPasswordHash;

  private @NotNull @PastOrPresent Instant createdAt;

  private @PastOrPresent Instant tombstonedAt;

  @OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
  private SpaceMember organizer;

  /** This field only exists to support Criteria API queries. It should not be accessed. */
  @OneToMany(mappedBy = SpaceMember_.SPACE)
  private Set<SpaceMember> members;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "organizer_user_id_ext"))
  private @NotNull UserIdExt organizerUserId;

  @Embedded private @NotNull SpacePreferences preferences;

  @Embedded private SearchVector searchVector;

  @OneToMany(mappedBy = SpaceStatistic_.SPACE, cascade = CascadeType.PERSIST)
  @MapKey(name = SpaceStatistic_.SPACE_STATISTIC_ID + "." + SpaceStatisticId_.TYPE)
  private @NotNull Map<SpaceStatisticType, SpaceStatistic> statistics;

  @Transient private SpaceStatistics loadedSpaceStats;

  // TODO [feature] add a SpaceInboxPreferences (that overrides global & space ones). Don't add it
  //  to this entity, but have it reference it.

  protected Space() {}

  private Space(@Nonnull Builder builder) {
    this.spaceId = Objects.requireNonNull(builder.spaceId);
    this.name = Objects.requireNonNull(builder.name);
    this.description = builder.description;
    this.locked = builder.locked;
    this.discoverable = builder.discoverable;
    this.candidatePasswordHash = Objects.requireNonNull(builder.candidatePasswordHash);
    this.advisorPasswordHash = Objects.requireNonNull(builder.advisorPasswordHash);
    this.createdAt = Objects.requireNonNull(builder.createdAt);
    this.tombstonedAt = null;
    this.preferences = Objects.requireNonNull(builder.preferences);
    this.statistics = new EnumMap<>(SpaceStatisticType.class);
  }

  static @Nonnull Builder newBuilder(
      @Nonnull SpaceIdExt spaceId,
      @Nonnull SpaceName name,
      @Nonnull String candidatePasswordHash,
      @Nonnull String advisorPasswordHash,
      @Nonnull User creator,
      @Nonnull Instant now) {
    return new Builder(spaceId, name, candidatePasswordHash, advisorPasswordHash, creator, now);
  }

  public void changeCandidatePassword(@Nonnull String candidatePasswordHash) {
    candidatePasswordChange.assertFor(this);
    this.candidatePasswordHash = candidatePasswordHash;
  }

  public void changeAdvisorPassword(@Nonnull String advisorPasswordHash) {
    advisorPasswordChange.assertFor(this);
    this.advisorPasswordHash = advisorPasswordHash;
  }

  public void changeName(@Nonnull SpaceName updatedName) {
    nameChange.assertFor(this);
    if (!name.equals(updatedName)) {
      name = updatedName;
    }
  }

  public void changeDescription(@Nonnull SpaceDescription updatedDescription) {
    descriptionChange.assertFor(this);
    if (!description.equals(updatedDescription)) {
      description = updatedDescription;
    }
  }

  public void lock() {
    if (locking.isGrantedFor(this, notThrowingOn(SpaceError.ALREADY_LOCKED))) {
      locked = true;
    }
  }

  public void unlock() {
    if (unLocking.isGrantedFor(this, notThrowingOn(SpaceError.ALREADY_UNLOCKED))) {
      locked = false;
    }
  }

  public void show() {
    if (showing.isGrantedFor(this, notThrowingOn(SpaceError.ALREADY_DISCOVERABLE))) {
      discoverable = true;
    }
  }

  public void hide() {
    if (hiding.isGrantedFor(this, notThrowingOn(SpaceError.ALREADY_HIDDEN))) {
      discoverable = false;
    }
  }

  /**
   * @return {@code true} iff the task was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(SpaceError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      return true;
    }
    return false;
  }

  /**
   * Returns the count for the space statistic of the given {@code type}.
   *
   * <p><strong>Performance note</strong>: if the statistics have not been loaded or the requested
   * type is not present, then a lazy load of all the space statistics is performed.
   *
   * @see #setLoadedStats(Set)
   */
  public int getStatCount(@Nonnull SpaceStatisticType type) {
    if (loadedSpaceStats == null) {
      loadedSpaceStats = SpaceStatistics.of(statistics);
    }
    return loadedSpaceStats.getCountOrElse(type, () -> statistics.get(type));
  }

  /**
   * Set the currently loaded statistics for the space.
   *
   * @see #getStatCount(SpaceStatisticType)
   */
  public void setLoadedStats(@Nonnull Set<SpaceStatistic> loadedSpaceStats) {
    this.loadedSpaceStats = SpaceStatistics.of(loadedSpaceStats);
  }

  public @Nonnull SpacePreferences getPreferences() {
    return SpacePreferences.copyOf(preferences);
  }

  public @Nonnull SpaceName getName() {
    return name;
  }

  public @Nonnull SpaceDescription getDescription() {
    return description;
  }

  public boolean isLocked() {
    return locked;
  }

  public boolean isDiscoverable() {
    return discoverable;
  }

  public @Nonnull SpaceIdExt getSpaceId() {
    return spaceId;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull SpaceMember getOrganizer() {
    return organizer;
  }

  /**
   * Sets the {@code organizer} of the space after creation.
   *
   * <p>This is needed to break the cyclic dependency between {@code SpaceMember} (as the organizer
   * of the space) and {@code Space}.
   *
   * <p><strong>Performance note</strong>: {@code statistics} are expected to be loaded.
   *
   * @throws IllegalStateException if the organizer has already been set
   */
  private void setOrganizer(@Nonnull User user, @Nonnull Instant now) {
    if (organizer != null) {
      throw new IllegalStateException("Organizer is already set");
    } else {
      organizer = SpaceMemberFactory.initializeOrganizer(this, user, now);
      organizerUserId = organizer.getUserId();
      statistics.get(SpaceStatisticType.MEMBERS).increaseCount();
    }
  }

  public @Nonnull UserIdExt getOrganizerUserId() {
    return organizerUserId;
  }

  public @Nonnull String getCandidatePasswordHash() {
    return candidatePasswordHash;
  }

  public @Nonnull String getAdvisorPasswordHash() {
    return advisorPasswordHash;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), spaceId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Space space)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(spaceId, space.spaceId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Space.class.getSimpleName() + "[", "]")
        .add("spaceId=" + spaceId)
        .toString();
  }

  /** Initializes the {@code statistics} of the space. */
  private void initializeStatistics() {
    this.statistics =
        Arrays.stream(SpaceStatisticType.values())
            .collect(toMap(Function.identity(), type -> SpaceStatistic.ofInitial(this, type)));
  }

  public enum SpaceLoadableField implements EntityLoadableField {
    ORGANIZER,
    ORGANIZER_USER,
    STATISTICS
  }

  public static class Builder {

    private final SpaceIdExt spaceId;
    private final SpaceName name;
    private final String candidatePasswordHash;
    private final String advisorPasswordHash;
    private final Instant createdAt;
    private final User creator;
    private final SpacePreferences preferences = SpacePreferences.ofDefault();
    private SpaceDescription description = emptyDescription();
    private boolean locked = false;
    private boolean discoverable = true;

    private Builder(
        @Nonnull SpaceIdExt spaceId,
        @Nonnull SpaceName name,
        @Nonnull String candidatePasswordHash,
        @Nonnull String advisorPasswordHash,
        @Nonnull User creator,
        @Nonnull Instant now) {
      this.spaceId = spaceId;
      this.name = name;
      this.candidatePasswordHash = candidatePasswordHash;
      this.advisorPasswordHash = advisorPasswordHash;
      this.createdAt = now;
      this.creator = creator;
    }

    public Builder description(@Nonnull SpaceDescription description) {
      this.description = description;
      return this;
    }

    public Builder locked(boolean locked) {
      this.locked = locked;
      return this;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public @Nonnull Space build() {
      final Space space = new Space(this);
      // FIXME [performance] statistics that are 0 need not be initialized in the DB. Instead, treat
      //  un-initialized as having value set to 0 (saves disk space).
      space.initializeStatistics();
      space.setOrganizer(creator, createdAt);
      space.raiseEvent(spaceCreated(space, space.getCreatedAt()));
      return space;
    }
  }
}
