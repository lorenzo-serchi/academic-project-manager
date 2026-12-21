/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface AnnouncementSpecification extends LeafSpecification<Announcement> {

  static @Nonnull ByIdIn announcementIdIs(@Nonnull AnnouncementIdExt id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByIdIn announcementIdIsIn(@Nonnull Set<AnnouncementIdExt> ids) {
    return new ByIdIn(ids);
  }

  static @Nonnull ByTombstoned announcementIsTombstoned() {
    return new ByTombstoned(true);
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

  static @Nonnull BySpace spaceIdIs(@Nonnull SpaceIdExt spaceId) {
    return new BySpace(SpaceSpecification.spaceIdIs(spaceId));
  }

  static @Nonnull BySpace spaceIdIsIn(@Nonnull Set<SpaceIdExt> spaceIds) {
    return new BySpace(SpaceSpecification.spaceIdIsIn(spaceIds));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheAnnouncement(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheAnnouncement(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  record ByIdIn(@Nonnull Set<AnnouncementIdExt> ids) implements AnnouncementSpecification {}

  record ByTombstoned(boolean value) implements AnnouncementSpecification {}

  record ByTitleContains(@Nonnull String substring) implements AnnouncementSpecification {}

  record ByMessageContains(@Nonnull String substring) implements AnnouncementSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements AnnouncementSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements AnnouncementSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements AnnouncementSpecification {}
}
