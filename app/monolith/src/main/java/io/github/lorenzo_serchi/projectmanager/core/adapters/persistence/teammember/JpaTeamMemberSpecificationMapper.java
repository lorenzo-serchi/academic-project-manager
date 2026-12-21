/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.teammember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Subquery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment.JpaAssignmentSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.team.JpaTeamSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.JpaUserSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByJoinedAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByJoinedBefore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByLeader;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.BySpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByTeam;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByTeamDbIdIsIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByUser;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.ByUserIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember_;

@ApplicationScoped
public class JpaTeamMemberSpecificationMapper extends JpaBaseSpecificationMapper<TeamMember, Long> {

  private final JpaTeamSpecificationMapper jpaTeamSpecificationMapper;
  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;
  private final JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper;
  private final JpaUserSpecificationMapper jpaUserSpecificationMapper;

  @Inject
  public JpaTeamMemberSpecificationMapper(
      @Nonnull JpaTeamSpecificationMapper jpaTeamSpecificationMapper,
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper,
      @Nonnull JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper,
      @Nonnull JpaUserSpecificationMapper jpaUserSpecificationMapper) {
    super(TeamMember.class);
    this.jpaTeamSpecificationMapper = jpaTeamSpecificationMapper;
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
    this.jpaSpaceMemberSpecificationMapper = jpaSpaceMemberSpecificationMapper;
    this.jpaUserSpecificationMapper = jpaUserSpecificationMapper;
  }

  public @Nonnull Subquery<Long> getTeamMemberDbIdsMatching(
      @Nonnull Specification<TeamMember> teamMemberSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        teamMemberSpecification,
        teamMember -> teamMember.get(AbstractBaseEntity_.id),
        Long.class,
        ctx,
        cb);
  }

  @Override
  protected final @Nonnull JpaSpecification<TeamMember> toJpaSpecification(
      @Nonnull LeafSpecification<TeamMember> spec) {
    if (spec instanceof TeamMemberSpecification teamMemberSpecification) {
      return switch (teamMemberSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByJoinedAfterOrAt byJoinedAfterOrAt -> toJpa(byJoinedAfterOrAt);
        case ByJoinedBefore byJoinedBefore -> toJpa(byJoinedBefore);
        case ByLeader byLeader -> toJpa(byLeader);
        case ByTeam byTeam -> toJpa(byTeam);
        case ByTeamDbIdIsIn byTeamDbIdIsIn -> toJpa(byTeamDbIdIsIn);
        case ByAssignment byAssignment -> toJpa(byAssignment);
        case BySpace bySpace -> toJpa(bySpace);
        case BySpaceMember bySpaceMember -> toJpa(bySpaceMember);
        case ByUser byUser -> toJpa(byUser);
        case ByUserIdIn byUserIdIn -> toJpa(byUserIdIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByIdIn s) {
    return (teamMember, cb, ctx) -> teamMember.get(TeamMember_.teamMemberId).in(s.ids());
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByDbIdIn s) {
    return (teamMember, cb, ctx) ->
        teamMember.get(TeamMember_.spaceMember).in(s.spaceMemberDbIds());
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByTombstoned s) {
    return (teamMember, cb, ctx) ->
        s.value()
            ? teamMember.get(TeamMember_.tombstonedAt).isNotNull()
            : teamMember.get(TeamMember_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByJoinedAfterOrAt s) {
    return (teamMember, cb, ctx) ->
        cb.greaterThanOrEqualTo(teamMember.get(TeamMember_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByJoinedBefore s) {
    return (teamMember, cb, ctx) -> cb.lessThan(teamMember.get(TeamMember_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByLeader s) {
    return (teamMember, cb, ctx) -> teamMember.get(TeamMember_.leader).equalTo(s.value());
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByTeam s) {
    return (teamMember, cb, ctx) ->
        teamMember
            .get(TeamMember_.team)
            .get(AbstractBaseEntity_.id)
            .in(jpaTeamSpecificationMapper.getTeamDbIdsMatching(s.teamSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByTeamDbIdIsIn s) {
    return (teamMember, cb, ctx) ->
        teamMember.get(TeamMember_.team).get(AbstractBaseEntity_.id).in(s.teamDbIds());
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByAssignment s) {
    return (teamMember, cb, ctx) -> {
      final Join<TeamMember, Team> team = ctx.join(teamMember, TeamMember_.team);
      return ctx.join(team, Team_.assignment, JoinType.LEFT)
          .get(AbstractBaseEntity_.id)
          .in(
              jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                  s.assignmentSpecification(), ctx, cb));
    };
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull BySpace s) {
    return (teamMember, cb, ctx) ->
        ctx.join(teamMember, TeamMember_.team)
            .get(Team_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull BySpaceMember s) {
    return (teamMember, cb, ctx) ->
        teamMember
            .get(TeamMember_.spaceMember)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaSpaceMemberSpecificationMapper.getSpaceMemberDbIdsMatching(
                    s.spaceMemberSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByUser s) {
    return (teamMember, cb, ctx) ->
        ctx.join(teamMember, TeamMember_.spaceMember)
            .get(SpaceMember_.user)
            .get(AbstractBaseEntity_.id)
            .in(jpaUserSpecificationMapper.getUserDbIdsMatching(s.userSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<TeamMember> toJpa(@Nonnull ByUserIdIn s) {
    return (teamMember, cb, ctx) -> teamMember.get(TeamMember_.userId).in(s.userIds());
  }
}
