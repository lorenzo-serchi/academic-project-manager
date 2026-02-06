/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.announcement;

import static org.codeberg.lorenzosm.core.domain.model.announcement.events.AnnouncementEventFactory.announcementCreated;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.announcement.events.AnnouncementEvent;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

@Entity
@NamedEntityGraph(
    name = Announcement.WITH_SPACE,
    attributeNodes = @NamedAttributeNode(value = "space"))
public class Announcement extends AggregateRoot<AnnouncementId, AnnouncementEvent> {

  static final String WITH_SPACE = "graph.Announcement.withSpace";

  @Embedded
  private @NotNull AnnouncementId announcementId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false, updatable = false)
  private @NotNull Space space;

  @Embedded
  private @NotNull AnnouncementTitle title;

  @Embedded
  private @NotNull AnnouncementMessage message;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @NotNull
  @PastOrPresent
  private Instant modifiedAt;

  protected Announcement() {}

  private Announcement(
      @Nonnull AnnouncementId announcementId,
      @Nonnull Space space,
      @Nonnull AnnouncementTitle title,
      @Nonnull AnnouncementMessage message) {
    this.announcementId = Objects.requireNonNull(announcementId);
    this.space = Objects.requireNonNull(space);
    this.title = Objects.requireNonNull(title);
    this.message = Objects.requireNonNull(message);
    this.createdAt = Instant.now();
    this.modifiedAt = this.createdAt;
  }

  static @Nonnull Announcement of(
      @Nonnull AnnouncementId announcementId,
      @Nonnull Space space,
      @Nonnull AnnouncementTitle title,
      @Nonnull AnnouncementMessage message) {
    final Announcement announcement = new Announcement(announcementId, space, title, message);
    announcement.raiseEvent(
        announcementCreated(announcementId, title, space.getSpaceId(), space.getName()));
    return announcement;
  }

  public void changeTitle(@Nonnull AnnouncementTitle title) {
    this.title = title;
    this.modifiedAt = Instant.now();
  }

  public void changeMessage(@Nonnull AnnouncementMessage message) {
    this.message = message;
    this.modifiedAt = Instant.now();
  }

  public @Nonnull AnnouncementId getAnnouncementId() {
    return announcementId;
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public @Nonnull AnnouncementTitle getTitle() {
    return title;
  }

  public @Nonnull AnnouncementMessage getMessage() {
    return message;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull Instant getModifiedAt() {
    return modifiedAt;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), announcementId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Announcement that)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(announcementId, that.announcementId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Announcement.class.getSimpleName() + "[", "]")
        .add("announcementId=" + announcementId)
        .toString();
  }

  public enum LoadStrategy implements EntityLoadStrategy<Announcement> {
    /** Load the announcement alongside the space it belongs to. */
    LOAD_WITH_SPACE(WITH_SPACE);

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
