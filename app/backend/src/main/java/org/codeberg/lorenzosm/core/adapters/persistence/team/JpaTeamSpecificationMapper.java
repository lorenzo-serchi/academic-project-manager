/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.team;

import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userFullNameContains;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserSpecificationMapper;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.ByDiscoverable;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.ByLeaderOfTeam;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.ByMemberFullNameContains;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.ByMemberOfTeam;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.BySpaceIdIn;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.BySpaceWhereUserIsMember;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.BySpaceWhereUserIsOrganizer;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.ByTeamIdIn;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSpecification.ByVerified;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember_;
import org.codeberg.lorenzosm.core.domain.model.team.Team_;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public class JpaTeamSpecificationMapper extends JpaBaseSpecificationMapper<Team> {

  private final JpaUserSpecificationMapper userSpecificationMapper;
  private final JpaSpaceUtils spaceUtils;

  public JpaTeamSpecificationMapper(
      @Nonnull JpaUserSpecificationMapper userPredicateMapper, @Nonnull JpaSpaceUtils spaceUtils) {
    this.userSpecificationMapper = userPredicateMapper;
    this.spaceUtils = spaceUtils;
  }

  @Override
  protected @Nonnull JpaSpecification<Team> toJpaSpecification(
      @Nonnull LeafSpecification<Team> spec) {
    if (spec instanceof TeamSpecification teamSpecification) {
      return switch (teamSpecification) {
        case ByTeamIdIn byTeamIdIn -> toJpa(byTeamIdIn);
        case BySpaceIdIn bySpaceIdIn -> toJpa(bySpaceIdIn);
        case ByMemberFullNameContains byMemberFullNameContains -> toJpa(byMemberFullNameContains);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByDiscoverable byDiscoverable -> toJpa(byDiscoverable);
        case ByMemberOfTeam byMemberOfTeam -> toJpa(byMemberOfTeam);
        case BySpaceWhereUserIsMember bySpaceWhereUserIsMember -> toJpa(bySpaceWhereUserIsMember);
        case BySpaceWhereUserIsOrganizer bySpaceWhereUserIsOrganizer ->
            toJpa(bySpaceWhereUserIsOrganizer);
        case ByLeaderOfTeam byLeaderOfTeam -> toJpa(byLeaderOfTeam);
        case ByVerified byVerified -> toJpa(byVerified);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByTeamIdIn s) {
    return (team, cq, cb) -> team.get(Team_.teamId).in(s.teamIds());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull BySpaceIdIn s) {
    return (team, cq, cb) -> team.join(Team_.space).get(Space_.spaceId).in(s.spaceIds());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByMemberFullNameContains s) {
    return (team, cq, cb) -> {

      // predicate to filter for users whose full name contains the substring
      final Subquery<User> sq = cq.subquery(User.class);
      final Root<User> user = sq.from(User.class);
      final Predicate userFullNameContainsSubstring =
          userSpecificationMapper.toCriteriaPredicate(
              userFullNameContains(s.substring()), user, cq, cb);

      // FIXME: [performance] cartesian explosion (!)
      return team.join(Team_.members)
          .join(TeamMember_.spaceMember)
          .join(SpaceMember_.user)
          .in(sq.select(user).where(userFullNameContainsSubstring));
    };
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (team, cq, cb) -> cb.greaterThanOrEqualTo(team.get(Team_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByCreatedBefore s) {
    return (team, cq, cb) -> cb.lessThan(team.get(Team_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByDiscoverable s) {
    return (team, cq, cb) -> cb.equal(team.get(Team_.discoverable), s.value());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByMemberOfTeam s) {
    return (team, cq, cb) -> cb.equal(team.join(Team_.members).get(TeamMember_.userId), s.userId());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByLeaderOfTeam s) {
    return (team, cq, cb) -> cb.equal(team.get(Team_.leaderUserId), s.userId());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull BySpaceWhereUserIsMember s) {
    return (team, cq, cb) ->
        team.get(Team_.space).in(spaceUtils.getSpacesWhereUserIsMember(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull BySpaceWhereUserIsOrganizer s) {
    return (team, cq, cb) ->
        team.get(Team_.space).in(spaceUtils.getSpacesWhereUserIsOrganizer(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByVerified s) {
    return (team, cq, cb) -> team.get(Team_.verified).equalTo(s.value());
  }
}
