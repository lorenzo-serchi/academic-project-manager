/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.spacemember.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface SpaceMemberSpecification extends LeafSpecification<SpaceMember> {

  static @Nonnull BySpaceMemberIdIn spaceMemberIdIsIn(@Nonnull Set<SpaceMemberId> ids) {
    return new BySpaceMemberIdIn(ids);
  }

  static @Nonnull BySpaceMemberIdIn spaceMemberIdIs(@Nonnull SpaceMemberId id) {
    return new BySpaceMemberIdIn(Set.of(id));
  }

  static @Nonnull ByMemberFullNameContains spaceMemberFullNameContains(@Nonnull String substring) {
    return new ByMemberFullNameContains(substring);
  }

  static @Nonnull BySpaceWhereUserIsMember userIsMemberOfTheSpaceOfTheSpaceMember(
      @Nonnull UserId userId) {
    return new BySpaceWhereUserIsMember(userId);
  }

  static @Nonnull ByRole spaceMemberHasRole(@Nonnull SpaceRole role) {
    return new ByRole(role);
  }

  static @Nonnull BySpaceIdIn spaceOfTheSpaceMemberHasIdIn(@Nonnull Set<SpaceId> spaceIds) {
    return new BySpaceIdIn(spaceIds);
  }

  static @Nonnull ByAvailableAdvisableTasks spaceMemberHasAvailableAdvisableTasks(int count) {
    return new ByAvailableAdvisableTasks(count);
  }

  static @Nonnull ByJoinedBefore spaceMemberJoinedBefore(@Nonnull Instant instant) {
    return new ByJoinedBefore(instant);
  }

  static @Nonnull ByJoinedAfterOrAt spaceMemberJoinedAfterOrAt(@Nonnull Instant instant) {
    return new ByJoinedAfterOrAt(instant);
  }

  record BySpaceMemberIdIn(@Nonnull Set<SpaceMemberId> ids) implements SpaceMemberSpecification {}

  record ByMemberFullNameContains(@Nonnull String substring) implements SpaceMemberSpecification {}

  record BySpaceWhereUserIsMember(@Nonnull UserId userId) implements SpaceMemberSpecification {}

  record ByRole(@Nonnull SpaceRole role) implements SpaceMemberSpecification {}

  record BySpaceIdIn(@Nonnull Set<SpaceId> spaceIds) implements SpaceMemberSpecification {}

  record ByAvailableAdvisableTasks(int count) implements SpaceMemberSpecification {}

  record ByJoinedBefore(@Nonnull Instant instant) implements SpaceMemberSpecification {}

  record ByJoinedAfterOrAt(@Nonnull Instant instant) implements SpaceMemberSpecification {}
}
