/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.team;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserUtils;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamCursor;
import org.codeberg.lorenzosm.core.application.services.team.internal.TeamEntityDto;
import org.codeberg.lorenzosm.core.application.services.team.internal.TeamQueryRepository;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@TransactionScoped
public class JpaTeamRepository extends JpaBaseRepository<Team, TeamCursor>
    implements TeamRepository, TeamQueryRepository {

  private final TeamProjector teamProjector;
  private final JpaUserUtils userUtils;

  @Inject
  public JpaTeamRepository(
      @Nonnull JpaTeamSpecificationMapper specificationMapper,
      @Nonnull JpaTeamSortRuleMapper sortRuleMapper,
      @Nonnull TeamProjector teamProjector,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig repositoryConfig,
      @Nonnull JpaUserUtils userUtils) {
    super(specificationMapper, sortRuleMapper, Team.class, em, repositoryConfig);
    this.teamProjector = teamProjector;
    this.userUtils = userUtils;
  }

  @Override
  public Optional<Team> findById(
      @Nonnull TeamId teamId, @Nonnull EntityLoadStrategy<Team> loadStrategy) {
    final TypedQuery<Team> q =
        em.createQuery("""
                    SELECT t
                    FROM Team t
                    WHERE t.teamId = :teamId
                    """,
                Team.class)
            .setParameter("teamId", teamId);
    Team team = null;
    try {
      team = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(team);
  }

  @Override
  public Optional<Team> findByAssignment(
      @Nonnull AssignmentId assignmentId, @Nonnull EntityLoadStrategy<Team> loadStrategy) {
    final TypedQuery<Team> q =
        em.createQuery(
                """
                    SELECT t
                    FROM Assignment a JOIN a.team t
                    WHERE a.assignmentId = :assignmentId
                    """,
                Team.class)
            .setParameter("", assignmentId);
    Team team = null;
    try {
      team = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(team);
  }

  @Override
  public boolean isTeamAssigned(@Nonnull TeamId teamId) {
    return em.createQuery("""
                SELECT COUNT(a)
                FROM Assignment a JOIN a.team t
                WHERE t.teamId = :teamId
                """,
            Long.class)
        .setParameter("teamId", teamId)
        .getSingleResult()
        > 0;
  }

  @Override
  public boolean isUserLeaderOfVerifiedAndUnassignedTeam(
      @Nonnull SpaceId spaceId, @Nonnull UserId userId) {
    return em.createQuery("""
            SELECT COUNT(t)
            FROM Team t JOIN t.space s
            WHERE s.spaceId = :spaceId
              AND t.leaderUserId = :userId
              AND t.verified = TRUE
              AND NOT EXISTS (
                SELECT a
                FROM Assignment a
                WHERE a.team = t
              )
            """, Long.class)
        .setParameter("spaceId", spaceId)
        .setParameter("userId", userId)
        .getSingleResult()
        > 0;
  }

  @Override
  public @Nonnull CursoredPage<TeamEntityDto> findAll(@Nonnull Query<Team, TeamCursor> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    // fetch the page of teams with a partial projection (mitigates cartesian explosion)
    final CriteriaQuery<TeamEntityDtoPartial> cq = cb.createQuery(TeamEntityDtoPartial.class);
    final Root<Team> team = cq.from(Team.class);
    cq.select(teamProjector.project(team, cb));
    final CursoredPage<TeamEntityDtoPartial> teamsPartial =
        super.findAll(team, query, cq, t -> new TeamCursor(t.id, t.lastActiveAt, t.createdAt));

    // fetch the user information separately
    final List<TeamEntityDtoPartial> teamsPartialData = teamsPartial.getData();
    final Set<UserId> leaderUserIds =
        teamsPartialData.stream()
            .map(TeamEntityDtoPartial::leaderUserId)
            .collect(Collectors.toSet());
    final Map<UserId, UserEntityDto> leaderUsers = userUtils.getUsers(leaderUserIds, em);

    // build the complete page
    final List<TeamEntityDto> teams = new ArrayList<>();
    for (TeamEntityDtoPartial teamPartial : teamsPartial.getData()) {
      final UserEntityDto leaderUser = leaderUsers.get(teamPartial.leaderUserId);
      teams.add(
          new TeamEntityDto(
              teamPartial.id,
              teamPartial.teamId,
              leaderUser,
              teamPartial.membersCount,
              teamPartial.verified,
              teamPartial.discoverable,
              teamPartial.createdAt,
              teamPartial.lastActiveAt));
    }

    return CursoredPage.<TeamEntityDto>newBuilder()
        .data(teams)
        .nextCursor(teamsPartial.nextCursor())
        .build();
  }

  /**
   * A partial team projection with basic fields including only the {@link UserId} of the leader.
   *
   * @see TeamEntityDtoPartial
   */
  public record TeamEntityDtoPartial(
      @Nonnull Long id,
      @Nonnull TeamId teamId,
      @Nonnull UserId leaderUserId,
      @Nonnull Integer membersCount,
      @Nonnull Boolean verified,
      @Nonnull Boolean discoverable,
      @Nonnull Instant createdAt,
      @Nonnull Instant lastActiveAt)
      implements EntityDto {}
}
