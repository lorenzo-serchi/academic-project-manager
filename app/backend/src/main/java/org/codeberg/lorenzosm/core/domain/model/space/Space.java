/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space;

import static org.codeberg.lorenzosm.core.domain.model.space.SpaceDescription.emptyDescription;
import static org.codeberg.lorenzosm.core.domain.model.space.events.SpaceEventFactory.spaceCreated;

import io.hypersistence.utils.hibernate.type.search.PostgreSQLTSVectorType;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.NamedSubgraph;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.space.events.SpaceEvent;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId_;
import org.hibernate.annotations.Type;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"name", "id"}))
@NamedEntityGraph(
    name = Space.WITH_ORGANIZER_AND_USER,
    attributeNodes = @NamedAttributeNode(value = "organizer", subgraph = "organizerUser"),
    subgraphs =
        @NamedSubgraph(name = "organizerUser", attributeNodes = @NamedAttributeNode("user")))
public class Space extends AggregateRoot<SpaceId, SpaceEvent> {

  public static final long MAX_LABELS = 20;
  static final String WITH_ORGANIZER_AND_USER = "graph.Space.withOrganizerAndUser";

  @Embedded
  private @NotNull SpaceId spaceId;

  @Embedded
  private @NotNull SpaceName name;

  @Embedded
  private @NotNull SpaceDescription description;

  private boolean locked;

  private boolean discoverable;

  private @NotBlank String candidatePasswordHash;

  private @NotBlank String advisorPasswordHash;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private SpaceMember organizer;

  private long membersCount;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserId_.ID, column = @Column(name = "organizer_user_id_ext"))
  private @NotNull UserId organizerUserId;

  @ElementCollection
  @CollectionTable(name = "space_preference")
  @MapKeyEnumerated(EnumType.STRING)
  @MapKeyColumn(name = "preference_type")
  @Column(name = "enabled")
  private @NotNull Map<SpacePreference, Boolean> preferences;

  // FIXME [portability] using Hibernate-specific annotation
  @Type(PostgreSQLTSVectorType.class)
  @Column(
      name = "search_vector",
      columnDefinition = "tsvector",
      insertable = false,
      updatable = false)
  private String searchVector;

  protected Space() {}

  private Space(@Nonnull Builder builder) {
    this.spaceId = Objects.requireNonNull(builder.spaceId);
    this.name = Objects.requireNonNull(builder.name);
    this.description = builder.spaceDescription;
    this.locked = builder.locked;
    this.discoverable = builder.discoverable;
    this.candidatePasswordHash = Objects.requireNonNull(builder.candidatePasswordHash);
    this.advisorPasswordHash = Objects.requireNonNull(builder.advisorPasswordHash);
    this.createdAt = Objects.requireNonNull(builder.createdAt);
    this.membersCount = builder.membersCount;
    this.preferences = new EnumMap<>(builder.preferences);
  }

  /**
   * Creates a space Builder.
   *
   * <p><Strong>Warning:</Strong> The builder provides no means to specify the organizer of the
   * space: it must be specified after creation for the object to be in a correct state.
   *
   * @see #setOrganizer(SpaceMember)
   */
  public static Builder newBuilder(
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName name,
      @Nonnull String candidatePasswordHash,
      @Nonnull String advisorPasswordHash) {
    return new Builder(spaceId, name, candidatePasswordHash, advisorPasswordHash);
  }

  public void setPreference(@Nonnull SpacePreference preference, boolean value) {
    this.preferences.put(preference, value);
  }

  public void changeCandidatePassword(@Nonnull String candidatePasswordHash) {
    this.candidatePasswordHash = candidatePasswordHash;
  }

  public void changeAdvisorPassword(@Nonnull String advisorPasswordHash) {
    this.advisorPasswordHash = advisorPasswordHash;
  }

  public void changeName(@Nonnull SpaceName name) {
    this.name = name;
  }

  public void changeDescription(@Nonnull SpaceDescription spaceDescription) {
    this.description = spaceDescription;
  }

  public void lock() {
    if (!locked) {
      locked = true;
    }
  }

  public void unlock() {
    if (locked) {
      locked = false;
    }
  }

  public void show() {
    discoverable = true;
  }

  public void hide() {
    discoverable = false;
  }

  public void setSpaceMembersCount(long count) {
    membersCount = count;
  }

  public void increaseMembersCount() {
    membersCount++;
  }

  public void decreaseMembersCount() {
    membersCount--;
  }

  public long getMembersCount() {
    return membersCount;
  }

  public @Nonnull Map<SpacePreference, Boolean> getPreferences() {
    return Map.copyOf(preferences);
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

  public @Nonnull SpaceId getSpaceId() {
    return spaceId;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  /**
   * Returns the organizer of the space.
   *
   * <p>The organizer may be null because it is set after creation.
   *
   * @see #setOrganizer(SpaceMember)
   */
  public @Nullable SpaceMember getOrganizer() {
    return organizer;
  }

  /**
   * Sets the organizer of the space after creation.
   *
   * <p>This is needed to break the cyclic dependency between {@code SpaceMember} (as the organizer
   * of the space) and {@code Space}.
   */
  public void setOrganizer(@Nonnull SpaceMember organizer) {
    if (this.organizer == null) {
      this.organizer = organizer;
      this.organizerUserId = organizer.getUserId();
      this.membersCount++;
    }
  }

  /**
   * Returns the user identifier of the organizer.
   *
   * <p>The organizer user id may be null because the organizer is set after creation.
   *
   * @see #setOrganizer(SpaceMember)
   */
  public @Nullable UserId getOrganizerUserId() {
    return organizerUserId;
  }

  public @Nonnull String getCandidatePasswordHash() {
    return candidatePasswordHash;
  }

  public @Nonnull String getAdvisorPasswordHash() {
    return advisorPasswordHash;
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
  public int hashCode() {
    return Objects.hash(super.hashCode(), spaceId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Space.class.getSimpleName() + "[", "]")
        .add("spaceId=" + spaceId)
        .toString();
  }

  public enum LoadStrategy implements EntityLoadStrategy<Space> {
    /** Load the space alongside the organizer and the associated user. */
    LOAD_WITH_ORGANIZER_AND_USER(WITH_ORGANIZER_AND_USER);

    private final String strategyId;

    LoadStrategy(@Nonnull String strategyId) {
      this.strategyId = strategyId;
    }

    @Override
    public @Nonnull String strategyId() {
      return strategyId;
    }
  }

  public static class Builder {

    private final int membersCount = 0;
    private final SpaceId spaceId;
    private final SpaceName name;
    private final String candidatePasswordHash;
    private final String advisorPasswordHash;
    private final Instant createdAt;
    private final Map<SpacePreference, Boolean> preferences = new EnumMap<>(SpacePreference.class);
    private SpaceDescription spaceDescription = emptyDescription();
    private boolean locked = false;
    private boolean discoverable = true;

    private Builder(
        @Nonnull SpaceId spaceId,
        @Nonnull SpaceName name,
        @Nonnull String candidatePasswordHash,
        @Nonnull String advisorPasswordHash) {
      this.spaceId = spaceId;
      this.name = name;
      this.candidatePasswordHash = candidatePasswordHash;
      this.advisorPasswordHash = advisorPasswordHash;
      this.createdAt = Instant.now();
    }

    public Builder description(@Nonnull SpaceDescription spaceDescription) {
      this.spaceDescription = spaceDescription;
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

    public Space build() {
      final Space space = new Space(this);
      space.raiseEvent(spaceCreated(spaceId, name));
      return space;
    }
  }
}
