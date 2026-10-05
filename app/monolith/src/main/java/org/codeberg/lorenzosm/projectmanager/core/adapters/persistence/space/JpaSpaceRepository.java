/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.space;

import static java.util.Collections.emptyMap;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberRepository;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.spacestatistic.JpaSpaceStatisticRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query.SpaceListOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query.SpaceListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.SpaceQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.SpaceEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.SpaceStatisticEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space.SpaceLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType.SpaceStatisticCategory;

@TransactionScoped
public class JpaSpaceRepository extends JpaAbstractRepository<Space, SpaceIdExt, SpaceLoadableField>
    implements SpaceRepository, SpaceQueryRepository {

  private final JpaSpaceMemberRepository jpaSpaceMemberRepository;
  private final JpaSpaceSpecificationMapper specificationMapper;
  private final JpaSpaceSortRuleMapper sortRuleMapper;
  private final JpaSpaceProjectionBundle defaultProjectionBundle;
  private final JpaSpaceStatisticRepository jpaSpaceStatisticRepository;

  @Inject
  public JpaSpaceRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaSpaceSpecificationMapper specificationMapper,
      @Nonnull JpaSpaceMemberRepository jpaSpaceMemberRepository,
      @Nonnull JpaSpaceSortRuleMapper sortRuleMapper,
      @Nonnull JpaSpaceProjectionBundle defaultProjectionBundle,
      @Nonnull JpaSpaceStatisticRepository jpaSpaceStatisticRepository) {
    super(
        Space.class,
        SpaceSpecification::spaceIdIs,
        SpaceSpecification::spaceIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.jpaSpaceMemberRepository = jpaSpaceMemberRepository;
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
    this.jpaSpaceStatisticRepository = jpaSpaceStatisticRepository;
  }

  @Override
  public @Nonnull CursoredPage<SpaceEntityDto> findAll(@Nonnull SpaceListQuery query) {
    final var optionalFieldsJob = OptionalFieldsJob.from(query).build();

    final CursoredPage<SpaceEntityDtoPartial> spacesPartialPage =
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            optionalFieldsJob,
            Space.class);

    // fetch missing data
    Map<Long, SpaceMemberEntityDto> membershipsMap = null;
    Map<Long, Set<SpaceStatisticEntityDto>> statisticsMap = null;
    for (SpaceListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
      switch (fieldToInclude) {
        case MEMBERSHIP -> {
          membershipsMap =
              query.memberUserId() != null
                  ? jpaSpaceMemberRepository.findMembershipsForSpaces(
                      SpaceSpecification.spaceDbIdIsIn(
                          spacesPartialPage.getFieldSet(SpaceEntityDtoPartial::id)),
                      query.memberUserId())
                  : emptyMap();
        }
        case ANNOUNCEMENT_STATS,
            LABEL_STATS,
            MEMBER_STATS,
            FAQ_STATS,
            TASK_STATS,
            TEAM_STATS,
            ASSIGNMENT_STATS -> {
          final Set<SpaceStatisticType> statisticTypesToFetch =
              query.fieldsToInclude().stream()
                  .map(
                      optionalField ->
                          switch (optionalField) {
                            case ANNOUNCEMENT_STATS -> {
                              optionalFieldsJob.setHandled(
                                  SpaceListOptionalField.ANNOUNCEMENT_STATS);
                              yield Set.of(SpaceStatisticType.ANNOUNCEMENTS);
                            }
                            case LABEL_STATS -> {
                              optionalFieldsJob.setHandled(SpaceListOptionalField.LABEL_STATS);
                              yield SpaceStatisticType.getTypesForCategory(
                                  SpaceStatisticCategory.LABEL);
                            }
                            case MEMBER_STATS -> {
                              optionalFieldsJob.setHandled(SpaceListOptionalField.MEMBER_STATS);
                              yield SpaceStatisticType.getTypesForCategory(
                                  SpaceStatisticCategory.MEMBER);
                            }
                            case FAQ_STATS -> {
                              optionalFieldsJob.setHandled(SpaceListOptionalField.FAQ_STATS);
                              yield SpaceStatisticType.getTypesForCategory(
                                  SpaceStatisticCategory.FAQ);
                            }
                            case TASK_STATS -> {
                              optionalFieldsJob.setHandled(SpaceListOptionalField.TASK_STATS);
                              yield SpaceStatisticType.getTypesForCategory(
                                  SpaceStatisticCategory.TASK);
                            }
                            case TEAM_STATS -> {
                              optionalFieldsJob.setHandled(SpaceListOptionalField.TEAM_STATS);
                              yield SpaceStatisticType.getTypesForCategory(
                                  SpaceStatisticCategory.TEAM);
                            }
                            case ASSIGNMENT_STATS -> {
                              optionalFieldsJob.setHandled(SpaceListOptionalField.ASSIGNMENT_STATS);
                              yield SpaceStatisticType.getTypesForCategory(
                                  SpaceStatisticCategory.ASSIGNMENT);
                            }
                            default -> null;
                          })
                  .filter(Objects::nonNull)
                  .flatMap(Set::stream)
                  .collect(Collectors.toSet());
          statisticsMap =
              jpaSpaceStatisticRepository.findStatisticsForSpacesMatching(
                  SpaceSpecification.spaceDbIdIsIn(
                      spacesPartialPage.getFieldSet(SpaceEntityDtoPartial::id)),
                  statisticTypesToFetch);
        }
      }
    }

    return toCompletePage(spacesPartialPage, membershipsMap, statisticsMap);
  }

  @Override
  protected @Nonnull EntityGraph<Space> toEntityGraph(
      @Nonnull Set<SpaceLoadableField> fieldsToLoad) {
    final EntityGraph<Space> graph = em.createEntityGraph(Space.class);
    for (SpaceLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case ORGANIZER -> graph.addAttributeNode(Space_.organizer);
            case ORGANIZER_USER ->
                graph.addSubgraph(Space_.organizer).addAttributeNode(SpaceMember_.user);
            case STATISTICS -> graph.addAttributeNode(Space_.statistics);
          };
    }
    return graph;
  }

  private @Nonnull CursoredPage<SpaceEntityDto> toCompletePage(
      @Nonnull CursoredPage<SpaceEntityDtoPartial> spacesPartialPage,
      @Nullable Map<Long, SpaceMemberEntityDto> membershipsMap,
      @Nullable Map<Long, Set<SpaceStatisticEntityDto>> statisticsMap) {
    return CursoredPage.mappingFrom(
        spacesPartialPage,
        spacePartial ->
            spacePartial
                .toCompleteDtoBuilder()
                .membership(membershipsMap != null ? membershipsMap.get(spacePartial.id()) : null)
                .organizer(
                    spacePartial.organizer() != null
                        ? spacePartial.organizer().toSummaryDto()
                        : null)
                .statistics(statisticsMap != null ? statisticsMap.get(spacePartial.id()) : null)
                .preferences(spacePartial.preferences())
                .build());
  }
}
