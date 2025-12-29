/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.team;

import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userIdIsIn;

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
import java.util.function.Function;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.CursoredPage;
import org.codeberg.lorenzosm.core.application.services.team.internal.TeamEntityDto;
import org.codeberg.lorenzosm.core.application.services.team.internal.TeamQueryRepository;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@TransactionScoped
public class JpaTeamRepository extends JpaBaseRepository<Team>
    implements TeamRepository, TeamQueryRepository {

  // FIXME: [Clean Architecture] does the user query repository belong here?
  private final UserQueryRepository userQueryRepository;
  private final TeamProjector teamProjector;

  @Inject
  public JpaTeamRepository(
      @Nonnull JpaTeamSpecificationMapper specificationMapper,
      @Nonnull JpaTeamSortRuleMapper sortRuleMapper,
      @Nonnull UserQueryRepository userQueryRepository,
      @Nonnull TeamProjector teamProjector,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig repositoryConfig) {
    super(specificationMapper, sortRuleMapper, em, repositoryConfig);
    this.userQueryRepository = userQueryRepository;
    this.teamProjector = teamProjector;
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
  public @Nonnull CursoredPage<TeamEntityDto> findAll(@Nonnull Query<Team> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    // fetch the page of teams with a partial projection (mitigates cartesian explosion)
    final CriteriaQuery<TeamEntityDtoPartial> cq = cb.createQuery(TeamEntityDtoPartial.class);
    final Root<Team> team = cq.from(Team.class);
    cq.select(teamProjector.project(team, cb));
    final CursoredPage<TeamEntityDtoPartial> teamsPartial = super.findAll(team, query, cq);

    // fetch the user information separately
    final List<TeamEntityDtoPartial> teamsPartialData = teamsPartial.getData();
    final Set<UserId> leaderUserIds =
        teamsPartialData.stream().map(TeamEntityDtoPartial::leaderUserId).collect(Collectors.toSet());
    final Query<User> userQuery =
        Query.<User>newBuilder()
            .limit(teamsPartial.count())
            .filter(userIdIsIn(leaderUserIds))
            .build();
    final Map<UserId, UserEntityDto> leaderUsers =
        userQueryRepository.findAll(userQuery)
            .getData().stream()
            .collect(Collectors.toMap(UserEntityDto::userId, Function.identity()));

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
              teamPartial.createdAt));
    }

    return CursoredPage.<TeamEntityDto>newBuilder()
        .data(teams)
        .prevCursor(teamsPartial.prevCursor())
        .nextCursor(teamsPartial.nextCursor())
        .build();
  }

  /**
   * A partial team projection with basic fields including only the {@link UserId} of the leader.
   *
   * @see TeamEntityDtoPartial
   */
  public record TeamEntityDtoPartial(
      Long id,
      TeamId teamId,
      UserId leaderUserId,
      Integer membersCount,
      Boolean verified,
      Boolean discoverable,
      Instant createdAt)
      implements EntityDto {}
}
