/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.announcement.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface AnnouncementSpecification extends LeafSpecification<Announcement> {

  static @Nonnull ByAnnouncementIdIn announcementIdIs(@Nonnull AnnouncementId id) {
    return new ByAnnouncementIdIn(Set.of(id));
  }

  static @Nonnull ByAnnouncementIdIn announcementIdIsIn(@Nonnull Set<AnnouncementId> ids) {
    return new ByAnnouncementIdIn(ids);
  }

  static @Nonnull BySpaceIdIn spaceIdIs(@Nonnull SpaceId spaceId) {
    return new BySpaceIdIn(Set.of(spaceId));
  }

  static @Nonnull BySpaceIdIn spaceIdIsIn(@Nonnull Set<SpaceId> spaceIds) {
    return new BySpaceIdIn(spaceIds);
  }

  static @Nonnull ByTitleContains announcementTitleContains(@Nonnull String substring) {
    return new ByTitleContains(substring);
  }

  static @Nonnull ByMessageContains announcementMessageContains(@Nonnull String substring) {
    return new ByMessageContains(substring);
  }

  static @Nonnull ByCreatedAfterOrAt announcementIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore announcementIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull BySpaceWhereUserIsMember userIsMemberOfTheSpaceOfTheAnnouncement(
      @Nonnull UserId userId) {
    return new BySpaceWhereUserIsMember(userId);
  }

  record ByAnnouncementIdIn(@Nonnull Set<AnnouncementId> ids)
      implements AnnouncementSpecification {}

  record BySpaceIdIn(@Nonnull Set<SpaceId> spaceIds) implements AnnouncementSpecification {}

  record ByTitleContains(@Nonnull String substring) implements AnnouncementSpecification {}

  record ByMessageContains(@Nonnull String substring) implements AnnouncementSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements AnnouncementSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements AnnouncementSpecification {}

  record BySpaceWhereUserIsMember(@Nonnull UserId userId) implements AnnouncementSpecification {}
}
