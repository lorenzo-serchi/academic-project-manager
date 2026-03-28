/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.team.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface TeamSpecification extends LeafSpecification<Team> {

  static @Nonnull ByTeamIdIn teamIdIs(@Nonnull TeamId teamId) {
    return new ByTeamIdIn(Set.of(teamId));
  }

  static @Nonnull ByTeamIdIn teamIdIsIn(@Nonnull Set<TeamId> teamIds) {
    return new ByTeamIdIn(teamIds);
  }

  static @Nonnull BySpaceIdIn spaceOfTeamHasIdIn(@Nonnull Set<SpaceId> spaceIds) {
    return new BySpaceIdIn(spaceIds);
  }

  static @Nonnull ByMemberFullNameContains teamMemberFullNameContains(@Nonnull String substring) {
    return new ByMemberFullNameContains(substring);
  }

  static @Nonnull ByCreatedAfterOrAt teamIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore teamIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByMemberOfTeam userIsTeamMember(@Nonnull UserId userId) {
    return new ByMemberOfTeam(userId);
  }

  static @Nonnull ByLeaderOfTeam userIsTeamLeader(@Nonnull UserId userId) {
    return new ByLeaderOfTeam(userId);
  }

  static @Nonnull ByDiscoverable teamIsDiscoverable() {
    return new ByDiscoverable(true);
  }

  static @Nonnull ByDiscoverable teamIsNotDiscoverable() {
    return new ByDiscoverable(false);
  }

  static @Nonnull BySpaceWhereUserIsOrganizer userIsOrganizerOfTheSpaceOfTheTeam(
      @Nonnull UserId userId) {
    return new BySpaceWhereUserIsOrganizer(userId);
  }

  static @Nonnull BySpaceWhereUserIsMember userIsMemberOfTheSpaceOfTheTeam(@Nonnull UserId userId) {
    return new BySpaceWhereUserIsMember(userId);
  }

  static @Nonnull ByVerified teamVerifiedStatusIs(boolean value) {
    return new ByVerified(value);
  }

  record ByTeamIdIn(@Nonnull Set<TeamId> teamIds) implements TeamSpecification {}

  record BySpaceIdIn(@Nonnull Set<SpaceId> spaceIds) implements TeamSpecification {}

  record ByMemberFullNameContains(@Nonnull String substring) implements TeamSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements TeamSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements TeamSpecification {}

  record ByMemberOfTeam(@Nonnull UserId userId) implements TeamSpecification {}

  record ByLeaderOfTeam(@Nonnull UserId userId) implements TeamSpecification {}

  record ByDiscoverable(boolean value) implements TeamSpecification {}

  record BySpaceWhereUserIsOrganizer(@Nonnull UserId userId) implements TeamSpecification {}

  record BySpaceWhereUserIsMember(@Nonnull UserId userId) implements TeamSpecification {}

  record ByVerified(boolean value) implements TeamSpecification {}
}
