/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.events.AnnouncementEventFactory.announcementCreated;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.events.AnnouncementEventFactory.announcementTombstoned;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementException.AnnouncementError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.events.AnnouncementEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;

@Entity
public class Announcement extends AggregateRoot<AnnouncementIdExt, AnnouncementEvent> {

  // Domain Assertions
  public static final DomainAssertion<Announcement> titleChange =
      (announcement, runner) -> {
        // nothing about an announcement stops its title from being changed
      };

  public static final DomainAssertion<Announcement> messageChange =
      (announcement, runner) -> {
        // nothing about an announcement stops its message from being changed
      };

  public static final DomainAssertion<Announcement> tombstoning =
      (announcement, runner) -> {
        // nothing about an announcement stops it from being tombstoned
      };

  @Embedded private @NotNull AnnouncementIdExt announcementId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Space space;

  @Embedded private @NotNull AnnouncementTitle title;

  @Embedded private @NotNull AnnouncementMessage message;

  private @NotNull @PastOrPresent Instant createdAt;

  private @PastOrPresent Instant modifiedAt;

  private @PastOrPresent Instant tombstonedAt;

  protected Announcement() {}

  private Announcement(
      @Nonnull AnnouncementIdExt announcementId,
      @Nonnull Space space,
      @Nonnull AnnouncementTitle title,
      @Nonnull AnnouncementMessage message,
      @Nonnull Instant now) {
    this.announcementId = Objects.requireNonNull(announcementId);
    this.space = Objects.requireNonNull(space);
    this.title = Objects.requireNonNull(title);
    this.message = Objects.requireNonNull(message);
    this.createdAt = now;
    this.modifiedAt = null;
    this.tombstonedAt = null;
  }

  static @Nonnull Announcement of(
      @Nonnull AnnouncementIdExt announcementId,
      @Nonnull Space space,
      @Nonnull AnnouncementTitle title,
      @Nonnull AnnouncementMessage message,
      @Nonnull Instant now) {
    final Announcement announcement = new Announcement(announcementId, space, title, message, now);
    announcement.raiseEvent(announcementCreated(announcement, announcement.getCreatedAt()));
    return announcement;
  }

  public void changeTitle(@Nonnull AnnouncementTitle updatedTitle, @Nonnull Instant now) {
    titleChange.assertFor(this);
    if (title.equals(updatedTitle)) {
      title = updatedTitle;
      modifiedAt = now;
    }
  }

  public void changeMessage(@Nonnull AnnouncementMessage updatedMessage, @Nonnull Instant now) {
    messageChange.assertFor(this);
    if (!message.equals(updatedMessage)) {
      message = updatedMessage;
      modifiedAt = now;
    }
  }

  /**
   * @return {@code true} iff the annonucement was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(AnnouncementError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      raiseEvent(announcementTombstoned(this, now));
      return true;
    }
    return false;
  }

  public @Nonnull AnnouncementIdExt getAnnouncementId() {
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

  public @Nullable Instant getModifiedAt() {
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

  public enum AnnouncementLoadableField implements EntityLoadableField {
    SPACE
  }
}
