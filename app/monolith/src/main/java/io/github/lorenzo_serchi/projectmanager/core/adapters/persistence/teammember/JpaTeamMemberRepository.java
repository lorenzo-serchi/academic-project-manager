/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.teammember;

import static java.util.stream.Collectors.toMap;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.query.JpaQuery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.team.JpaTeamSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.UserEntityDtoPartial;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.query.TeamMemberQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TeamMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember.TeamMemberLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember_;

@TransactionScoped
public class JpaTeamMemberRepository
    extends JpaAbstractRepository<TeamMember, TeamMemberIdExt, TeamMemberLoadableField>
    implements TeamMemberRepository, TeamMemberQueryRepository {

  private static final String TEAM_DB_ID_ALIAS = "team_id";
  private static final String TEAM_MEMBER_ALIAS = "team_teamMember";
  private final Clock clock;
  private final JpaTeamMemberSpecificationMapper specificationMapper;
  private final JpaTeamMemberProjectionBundle defaultProjectionBundle;
  private final JpaTeamMemberSortRuleMapper sortRuleMapper;
  private final JpaTeamSpecificationMapper jpaTeamSpecificationMapper;

  @Inject
  public JpaTeamMemberRepository(
      @Nonnull Clock clock,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaTeamMemberSpecificationMapper specificationMapper,
      @Nonnull JpaTeamMemberSortRuleMapper sortRuleMapper,
      @Nonnull JpaTeamMemberProjectionBundle defaultProjectionBundle,
      @Nonnull JpaTeamSpecificationMapper jpaTeamSpecificationMapper) {
    super(
        TeamMember.class,
        TeamMemberSpecification::teamMemberIdIs,
        TeamMemberSpecification::teamMemberIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.clock = clock;
    this.defaultProjectionBundle = defaultProjectionBundle;
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.jpaTeamSpecificationMapper = jpaTeamSpecificationMapper;
  }

  @Override
  protected @Nonnull EntityGraph<TeamMember> toEntityGraph(
      @Nonnull Set<TeamMemberLoadableField> fieldsToLoad) {
    final EntityGraph<TeamMember> graph = em.createEntityGraph(TeamMember.class);
    for (TeamMemberLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case TEAM -> graph.addAttributeNode(TeamMember_.team);
            case SPACE_MEMBER -> graph.addAttributeNode(TeamMember_.spaceMember);
            case SPACE_MEMBER_USER ->
                graph.addSubgraph(TeamMember_.spaceMember).addAttributeNode(SpaceMember_.user);
          };
    }
    return graph;
  }

  @Override
  public @Nonnull CursoredPage<TeamMemberEntityDto> findAll(@Nonnull TeamMemberListQuery query) {
    return CursoredPage.mappingFrom(
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            OptionalFieldsJob.from(query).build(),
            TeamMember.class),
        partialTeamMember ->
            partialTeamMember.toCompleteDtoBuilder(UserEntityDtoPartial::toSummaryDto).build());
  }

  public @Nonnull Map<Long, CursoredPage<TeamMemberEntityDto>> findMembersGroupingByTeamsMatching(
      @Nonnull Specification<Team> teamSpecification,
      @Nonnull List<TeamMemberSortRule> sortRules,
      int limitPerPage) {
    return JpaQuery.from(TeamMember.class, em)
        .project(
            (teamMember, ctx) ->
                JpaBasicProjection.newBuilder()
                    .addSelection(teamMember.get(TeamMember_.team).alias(TEAM_DB_ID_ALIAS))
                    .addProjection(
                        defaultProjectionBundle.projectNonOptionalFields(teamMember, ctx),
                        defaultProjectionBundle.getProjectionType(),
                        TEAM_MEMBER_ALIAS)
                    .build())
        .filteringBy(
            (teamMember, cb, ctx) ->
                jpaTeamSpecificationMapper.toCriteriaPredicate(
                    teamSpecification, ctx.join(teamMember, TeamMember_.team), cb, ctx))
        .sortingBy(
            (teamMember, ctx) ->
                sortRuleMapper.toJpaSortRules(
                    new TeamMemberCursor(clock.instant()),
                    CursorDirection.NEXT,
                    sortRules,
                    teamMember,
                    ctx))
        .getCursoredPagesGroupedBy(
            (proj, tuple) -> proj.get(TEAM_DB_ID_ALIAS, Long.class, tuple),
            defaultProjectionBundle.getEntityDtoExtractor(),
            defaultProjectionBundle.getCursorExtractor(),
            limitPerPage)
        .entrySet()
        .stream()
        .collect(
            toMap(
                Entry::getKey,
                e ->
                    CursoredPage.mappingFrom(
                        e.getValue(),
                        partialTeamMember ->
                            partialTeamMember.toSummaryDto(UserEntityDtoPartial::toSummaryDto))));
  }
}
