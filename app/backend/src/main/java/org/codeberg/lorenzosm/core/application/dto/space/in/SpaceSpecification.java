/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.space.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface SpaceSpecification extends LeafSpecification<Space> {

  static @Nonnull BySpaceMatchesTextSearch spaceMatchesTextSearchQuery(
      @Nonnull String textSearchQuery) {
    return new BySpaceMatchesTextSearch(textSearchQuery);
  }

  static @Nonnull BySpaceIdIn spaceIdIs(@Nonnull SpaceId spaceId) {
    return new BySpaceIdIn(Set.of(spaceId));
  }

  static @Nonnull BySpaceIdIn spaceIdIsIn(@Nonnull Set<SpaceId> spaceIds) {
    return new BySpaceIdIn(spaceIds);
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

  static @Nonnull ByOrganizerIn spaceOrganizerHasUserId(@Nonnull UserId id) {
    return new ByOrganizerIn(Set.of(id));
  }

  static @Nonnull ByOrganizerIn spaceOrganizerHasUserIdIn(@Nonnull Set<UserId> ids) {
    return new ByOrganizerIn(ids);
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

  static @Nonnull ByLocked spaceIsHidden() {
    return new ByLocked(false);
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

  static @Nonnull ByMemberOfSpace userIsMemberOfTheSpace(@Nonnull UserId userId) {
    return new ByMemberOfSpace(userId);
  }

  record BySpaceMatchesTextSearch(@Nonnull String value) implements SpaceSpecification {}

  record BySpaceIdIn(@Nonnull Set<SpaceId> ids) implements SpaceSpecification {}

  record ByName(@Nonnull SpaceName value) implements SpaceSpecification {}

  record ByNameContains(@Nonnull String substring) implements SpaceSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements SpaceSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements SpaceSpecification {}

  record ByOrganizerIn(@Nonnull Set<UserId> ids) implements SpaceSpecification {}

  record ByLocked(boolean value) implements SpaceSpecification {}

  record ByDiscoverable(boolean value) implements SpaceSpecification {}

  record ByMemberOfSpace(@Nonnull UserId userId) implements SpaceSpecification {}
}
