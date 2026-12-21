/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.team;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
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
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.teammember.JpaTeamMemberSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.ByAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.ByCreatedAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.ByCreatedBefore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.ByDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.ByDiscoverable;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.BySpaceDbIdIsIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.ByStatusIsIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.ByTeamLeaderUserIdIs;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.ByTeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team_;

@ApplicationScoped
public class JpaTeamSpecificationMapper extends JpaBaseSpecificationMapper<Team, Long> {

  private final JpaTeamMemberSpecificationMapper jpaTeamMemberSpecificationMapper;
  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaTeamSpecificationMapper(
      @Nonnull JpaTeamMemberSpecificationMapper jpaTeamMemberSpecificationMapper,
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(Team.class);
    this.jpaTeamMemberSpecificationMapper = jpaTeamMemberSpecificationMapper;
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  public @Nonnull Subquery<Long> getTeamDbIdsMatching(
      @Nonnull Specification<Team> teamSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        teamSpecification, team -> team.get(AbstractBaseEntity_.id), Long.class, ctx, cb);
  }

  @Override
  protected final @Nonnull JpaSpecification<Team> toJpaSpecification(
      @Nonnull LeafSpecification<Team> spec) {
    if (spec instanceof TeamSpecification teamSpecification) {
      return switch (teamSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByDiscoverable byDiscoverable -> toJpa(byDiscoverable);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByStatusIsIn byStatusIsIn -> toJpa(byStatusIsIn);
        case ByTeamMember byTeamMember -> toJpa(byTeamMember);
        case ByTeamLeaderUserIdIs byTeamLeaderUserIdIs -> toJpa(byTeamLeaderUserIdIs);
        case ByAssignment byAssignment -> toJpa(byAssignment);
        case BySpace bySpace -> toJpa(bySpace);
        case BySpaceDbIdIsIn bySpaceDbIdIsIn -> toJpa(bySpaceDbIdIsIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByIdIn s) {
    return (team, cb, ctx) -> team.get(Team_.teamId).in(s.teamIds());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByDbIdIn s) {
    return (team, cb, ctx) -> team.get(AbstractBaseEntity_.id).in(s.teamDbIds());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByTombstoned s) {
    return (team, cb, ctx) ->
        s.value()
            ? team.get(Team_.tombstonedAt).isNotNull()
            : team.get(Team_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByDiscoverable s) {
    return (team, cb, ctx) -> cb.equal(team.get(Team_.discoverable), s.value());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (team, cb, ctx) -> cb.greaterThanOrEqualTo(team.get(Team_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByCreatedBefore s) {
    return (team, cb, ctx) -> cb.lessThan(team.get(Team_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByStatusIsIn s) {
    return (team, cb, ctx) -> team.get(Team_.status).in(s.states());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByTeamMember s) {
    return (team, cb, ctx) ->
        // FIXME [performance] use JpaContext#join
        team.join(Team_.members)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaTeamMemberSpecificationMapper.getTeamMemberDbIdsMatching(
                    s.teamMemberSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByTeamLeaderUserIdIs s) {
    return (team, cb, ctx) -> cb.equal(team.get(Team_.leaderUserId), s.userId());
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull ByAssignment s) {
    return (team, cb, ctx) ->
        ctx.join(team, Team_.assignment, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                    s.assignmentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull BySpace s) {
    return (team, cb, ctx) ->
        team.get(Team_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Team> toJpa(@Nonnull BySpaceDbIdIsIn s) {
    return (team, cb, ctx) -> team.get(Team_.space).get(AbstractBaseEntity_.id).in(s.spaceDbIds());
  }
}
