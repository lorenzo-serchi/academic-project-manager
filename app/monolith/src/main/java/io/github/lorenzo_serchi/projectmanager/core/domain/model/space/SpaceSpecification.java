/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.space;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface SpaceSpecification extends LeafSpecification<Space> {

  static @Nonnull ByIdIn spaceIdIs(@Nonnull SpaceIdExt spaceId) {
    return new ByIdIn(Set.of(spaceId));
  }

  static @Nonnull ByIdIn spaceIdIsIn(@Nonnull Set<SpaceIdExt> spaceIds) {
    return new ByIdIn(spaceIds);
  }

  static @Nonnull ByDbIdIn spaceDbIdIs(long spaceDbId) {
    return new ByDbIdIn(Set.of(spaceDbId));
  }

  static @Nonnull ByDbIdIn spaceDbIdIsIn(@Nonnull Set<Long> spaceDbIds) {
    return new ByDbIdIn(Set.copyOf(spaceDbIds));
  }

  static @Nonnull ByTombstoned spaceIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByTextSearch spaceMatchesTextSearchQuery(@Nonnull String textSearchQuery) {
    return new ByTextSearch(textSearchQuery);
  }

  static @Nonnull ByName spaceHasName(@Nonnull SpaceName value) {
    return new ByName(value);
  }

  static @Nonnull ByNameContains spaceNameContains(@Nonnull String substring) {
    return new ByNameContains(substring);
  }

  static @Nonnull ByCreatedBefore spaceIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByCreatedAfterOrAt spaceIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByOrganizerUserIdIn userIsOrganizerOfTheSpace(@Nonnull UserIdExt id) {
    return new ByOrganizerUserIdIn(Set.of(id));
  }

  static @Nonnull ByOrganizerUserIdIn spaceOrganizerUserIdIsIn(@Nonnull Set<UserIdExt> ids) {
    return new ByOrganizerUserIdIn(ids);
  }

  static @Nonnull ByLocked spaceIsLocked() {
    return new ByLocked(true);
  }

  static @Nonnull ByLocked spaceIsNotLocked() {
    return new ByLocked(false);
  }

  static @Nonnull ByLocked spaceLockedStatusIs(boolean value) {
    return new ByLocked(value);
  }

  static @Nonnull ByDiscoverable spaceIsHidden() {
    return new ByDiscoverable(false);
  }

  static @Nonnull ByDiscoverable spaceDiscoverableStatusIs(boolean value) {
    return new ByDiscoverable(value);
  }

  static @Nonnull ByDiscoverable spaceIsNotDiscoverable() {
    return new ByDiscoverable(false);
  }

  static @Nonnull ByDiscoverable spaceIsDiscoverable() {
    return new ByDiscoverable(true);
  }

  static @Nonnull BySpaceMember userIsMemberOfTheSpace(@Nonnull UserIdExt userId) {
    return new BySpaceMember(
        Specification.bothHold(
            SpaceMemberSpecification.spaceMemberUserIdIs(userId),
            SpaceMemberSpecification.spaceMemberHasNotLeftTheSpace()));
  }

  record ByIdIn(@Nonnull Set<SpaceIdExt> ids) implements SpaceSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> spaceDbIds) implements SpaceSpecification {}

  record ByTombstoned(boolean value) implements SpaceSpecification {}

  record ByTextSearch(@Nonnull String value) implements SpaceSpecification {}

  record ByName(@Nonnull SpaceName value) implements SpaceSpecification {}

  record ByNameContains(@Nonnull String substring) implements SpaceSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements SpaceSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements SpaceSpecification {}

  record ByOrganizerUserIdIn(@Nonnull Set<UserIdExt> ids) implements SpaceSpecification {}

  record ByLocked(boolean value) implements SpaceSpecification {}

  record ByDiscoverable(boolean value) implements SpaceSpecification {}

  record BySpaceMember(@Nonnull Specification<SpaceMember> spaceMemberSpecification)
      implements SpaceSpecification {}
}
