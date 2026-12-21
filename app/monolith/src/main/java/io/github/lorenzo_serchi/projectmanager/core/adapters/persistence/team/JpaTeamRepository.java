/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.team;

import static java.util.stream.Collectors.toMap;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.teamDbIdIsIn;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.transaction.TransactionScoped;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.UnhandledOptionalFieldException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.teammember.JpaTeamMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.JpaUserRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.TeamQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TeamEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TeamMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.UserEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team.TeamLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@TransactionScoped
public class JpaTeamRepository extends JpaAbstractRepository<Team, TeamIdExt, TeamLoadableField>
    implements TeamRepository, TeamQueryRepository {

  private final JpaUserRepository jpaUserRepository;
  private final JpaTeamMemberRepository jpaTeamMemberRepository;
  private final JpaTeamSpecificationMapper specificationMapper;
  private final JpaTeamSortRuleMapper sortRuleMapper;
  private final JpaTeamProjectionBundle defaultProjectionBundle;

  @Inject
  public JpaTeamRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaTeamSpecificationMapper specificationMapper,
      @Nonnull JpaTeamSortRuleMapper sortRuleMapper,
      @Nonnull JpaTeamProjectionBundle defaultProjectionBundle,
      @Nonnull JpaUserRepository jpaUserRepository,
      @Nonnull JpaTeamMemberRepository jpaTeamMemberRepository) {
    super(
        Team.class,
        TeamSpecification::teamIdIs,
        TeamSpecification::teamIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
    this.jpaUserRepository = jpaUserRepository;
    this.jpaTeamMemberRepository = jpaTeamMemberRepository;
  }

  @Override
  public @Nonnull CursoredPage<TeamEntityDto> findAll(@Nonnull TeamListQuery query) {
    final var optionalFieldsJob = OptionalFieldsJob.from(query).build();

    // fetch the page of teams with a partial projection
    final CursoredPage<TeamEntityDtoPartial> partialTeamsPage =
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            optionalFieldsJob,
            Team.class);

    // fetch missing data
    final Map<UserIdExt, UserEntityDto> leaderUsersMap =
        jpaUserRepository.findUsersMappedById(
            partialTeamsPage.getFieldSet(TeamEntityDtoPartial::leaderUserId));
    final Set<Long> teamDbIds = partialTeamsPage.getFieldSet(TeamEntityDtoPartial::id);
    Map<Long, Boolean> teamPublishingConsentsMap = null;
    Map<Long, CursoredPage<TeamMemberEntityDto>> teamMembersMap = null;
    for (TeamListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
      switch (fieldToInclude) {
        case PUBLISHING_CONSENT ->
            teamPublishingConsentsMap = getPublishingConsentForTeams(teamDbIds);
        case MEMBERS ->
            teamMembersMap =
                jpaTeamMemberRepository.findMembersGroupingByTeamsMatching(
                    teamDbIdIsIn(teamDbIds),
                    query.teamMembersSortRules(),
                    query.teamMembersLimit());
        default -> throw new UnhandledOptionalFieldException(fieldToInclude);
      }
    }

    // build the complete page
    return toCompletePage(
        partialTeamsPage, leaderUsersMap, teamPublishingConsentsMap, teamMembersMap);
  }

  @Override
  protected @Nonnull EntityGraph<Team> toEntityGraph(@Nonnull Set<TeamLoadableField> fieldsToLoad) {
    final EntityGraph<Team> graph = em.createEntityGraph(Team.class);
    for (TeamLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case SPACE -> graph.addAttributeNode(Team_.space);
            case ASSIGNMENT -> graph.addAttributeNode(Team_.assignment);
            case MEMBERS -> graph.addAttributeNode(Team_.members);
            case MEMBERS_SPACE_MEMBER ->
                graph.addElementSubgraph(Team_.members).addAttributeNode(TeamMember_.spaceMember);
            case LEADER -> graph.addAttributeNode(Team_.leader);
          };
    }
    return graph;
  }

  private @Nonnull CursoredPage<TeamEntityDto> toCompletePage(
      @Nonnull CursoredPage<TeamEntityDtoPartial> partialTeamsPage,
      @Nonnull Map<UserIdExt, UserEntityDto> teamLeaderUsersMap,
      @Nullable Map<Long, Boolean> teamPublishingConsentsMap,
      @Nullable Map<Long, CursoredPage<TeamMemberEntityDto>> teamMembersMap) {
    return CursoredPage.mappingFrom(
        partialTeamsPage,
        teamPartial ->
            teamPartial
                .toCompleteDtoBuilder(teamLeaderUsersMap.get(teamPartial.leaderUserId()))
                .publishingConsent(
                    teamPublishingConsentsMap != null
                        ? teamPublishingConsentsMap.get(teamPartial.id())
                        : null)
                .spaceId(teamPartial.spaceId())
                .spaceName(teamPartial.spaceName())
                .members(teamMembersMap != null ? teamMembersMap.get(teamPartial.id()) : null)
                .assignment(
                    teamPartial.assignmentPartial() != null
                        ? teamPartial.assignmentPartial().toSummaryDto()
                        : null)
                .build());
  }

  @Override
  public void increaseTeamMembersCount(@Nonnull Team team, int teamMembersLimit) {
    final int affectedCount =
        em.createQuery(
                """
                UPDATE Team t
                SET t.membersCount = t.membersCount + 1
                WHERE t.membersCount + 1 <= :teamMembersLimit
                """)
            .setParameter("teamMembersLimit", teamMembersLimit)
            .executeUpdate();
    if (affectedCount == 0) {
      throw TeamException.ofMembersLimitReached(teamMembersLimit);
    }
  }

  @Override
  public void decreaseTeamMembersCount(@Nonnull Team team) {
    em.createQuery("UPDATE Team t SET t.membersCount = t.membersCount - 1").executeUpdate();
  }

  @Override
  public boolean getPublishingConsent(@Nonnull Team team) {
    return em.createQuery(
"""
SELECT
  NOT EXISTS (
    SELECT 1
    FROM Team team t JOIN team.members tm
    WHERE t.id = :teamDbId
      AND tm.publishingConsent = FALSE)
""",
            Boolean.class)
        .setParameter("teamDbId", team.getId())
        .getSingleResult();
  }

  private @Nonnull Map<Long, Boolean> getPublishingConsentForTeams(@Nonnull Set<Long> teamDbIds) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
    final Root<Team> team = cq.from(Team.class);

    final Subquery<TeamMember> sq = cq.subquery(TeamMember.class);
    final Root<TeamMember> teamMember = sq.from(TeamMember.class);
    sq.select(teamMember)
        .where(
            cb.and(
                cb.equal(teamMember.get(TeamMember_.team), team),
                cb.isTrue(teamMember.get(TeamMember_.publishingConsent))));

    final Set<Long> teamsGivingPublishingConsent =
        em.createQuery(
                cq.select(team.get(AbstractBaseEntity_.id))
                    .where(cb.and(team.get(AbstractBaseEntity_.id).in(teamDbIds), team.in(sq))))
            .getResultStream()
            .collect(Collectors.toSet());

    return teamDbIds.stream()
        .collect(toMap(Function.identity(), teamsGivingPublishingConsent::contains));
  }
}
