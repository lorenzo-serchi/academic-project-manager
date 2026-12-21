/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacestatistic;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Function;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.EntityIdExt;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEvent;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.util.statistics.StatisticAggregator;
import io.github.lorenzo_serchi.projectmanager.common.util.statistics.StatisticUpdates;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.SpaceStatisticEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.events.AnnouncementCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.events.AnnouncementEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.events.AnnouncementTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AdvisorAdded;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AdvisorRemoved;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentEnded;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentProgressChanged;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentPublishedStatusChanged;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentScoreChanged;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.FaqCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.FaqDraftedStatusChanged;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.FaqEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.FaqTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.LabelAssignedToFaq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events.LabelRemovedFromFaq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.AssignmentProgressReviewRequested;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestReviewed;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.TaskAssignmentRequested;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.TeamJoinRequested;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.TeamVerificationRequested;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events.SpaceMemberCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events.SpaceMemberEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic.SpaceStatisticId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic.SpaceStatisticLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic_.SpaceStatisticId_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.LabelAssignedToTask;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.LabelRemovedFromTask;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskDrafted;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskUnDrafted;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamDiscoverabilityChanged;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamVerified;

@TransactionScoped
public class JpaSpaceStatisticRepository
    extends JpaAbstractRepository<SpaceStatistic, SpaceStatisticId, SpaceStatisticLoadableField>
    implements SpaceStatisticRepository {

  private static final StatisticAggregator<SpaceStatisticType> spaceStats =
      StatisticAggregator.fromType(SpaceStatisticType.class);
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaSpaceStatisticRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaSpaceStatisticSpecificationMapper specificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(
        SpaceStatistic.class,
        SpaceStatisticSpecification::spaceStatisticIdIs,
        null,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  public @Nonnull Map<Long, Set<SpaceStatisticEntityDto>> findStatisticsForSpacesMatching(
      @Nonnull Specification<Space> spaceSpecification,
      @Nonnull Set<SpaceStatisticType> statisticTypes) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Tuple> cq = cb.createTupleQuery();
    final JpaContext ctx = JpaContext.from(cq);
    final Root<SpaceStatistic> spaceStat = cq.from(SpaceStatistic.class);
    final Join<SpaceStatistic, Space> space = ctx.join(spaceStat, SpaceStatistic_.space);
    return em
        .createQuery(
            cq.select(
                    cb.tuple(
                        space.get(AbstractBaseEntity_.id).alias("space_id"),
                        spaceStat
                            .get(SpaceStatistic_.spaceStatisticId)
                            .get(SpaceStatisticId_.type)
                            .alias("stat_type"),
                        spaceStat.get(SpaceStatistic_.value).alias("stat_value")))
                .where(
                    cb.and(
                        spaceStat
                            .get(SpaceStatistic_.space)
                            .get(AbstractBaseEntity_.id)
                            .in(
                                jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(
                                    spaceSpecification, ctx, cb))),
                    spaceStat
                        .get(SpaceStatistic_.spaceStatisticId)
                        .get(SpaceStatisticId_.type)
                        .in(statisticTypes)))
        .getResultStream()
        .collect(groupingBy(tuple -> tuple.get("space_id", Long.class), toSet()))
        .entrySet()
        .stream()
        .collect(
            toMap(
                Entry::getKey,
                entry ->
                    entry.getValue().stream()
                        .map(
                            tuple ->
                                new SpaceStatisticEntityDto(
                                    tuple.get("stat_type", SpaceStatisticType.class),
                                    tuple.get("stat_value", Short.class)))
                        .collect(toSet())));
  }

  @Override
  public void onAnnouncementEvents(
      @Nonnull Space space, @Nonnull Set<AnnouncementEvent> announcementEvents) {
    onDomainEvents(
        space,
        announcementEvents,
        announcementEvent ->
            switch (announcementEvent) {
              case AnnouncementCreated ignored ->
                  spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.ANNOUNCEMENTS);
              case AnnouncementTombstoned ignored ->
                  spaceStats.getUpdatesForDecreaseOf(SpaceStatisticType.ANNOUNCEMENTS);
            });
  }

  @Override
  public void onAssignmentEvents(
      @Nonnull Space space, @Nonnull Set<AssignmentEvent> assignmentEvents) {
    onDomainEvents(
        space,
        assignmentEvents,
        assignmentEvent ->
            switch (assignmentEvent) {
              case AssignmentCreated ignored ->
                  StatisticUpdates.<SpaceStatisticType>newBuilder()
                      .add(
                          spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.ACTIVE_ASSIGNMENTS))
                      .add(spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.ASSIGNED_TASKS))
                      .add(spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.ACTIVE_TEAMS))
                      .build();
              case AssignmentEnded ignored ->
                  StatisticUpdates.<SpaceStatisticType>newBuilder()
                      .add(
                          spaceStats.getUpdatesForTransition(
                              SpaceStatisticType.ACTIVE_ASSIGNMENTS,
                              SpaceStatisticType.ARCHIVED_ASSIGNMENTS))
                      .add(
                          spaceStats.getUpdatesForTransition(
                              SpaceStatisticType.ACTIVE_TEAMS, SpaceStatisticType.RETIRED_TEAMS))
                      .build();
              case AssignmentPublishedStatusChanged ignored ->
                  spaceStats.getUpdatesForTransition(
                      SpaceStatisticType.ARCHIVED_ASSIGNMENTS,
                      SpaceStatisticType.PUBLISHED_ASSIGNMENTS);
              case AssignmentTombstoned assignmentTombstoned ->
                  switch (assignmentTombstoned.status()) {
                    case ACTIVE ->
                        spaceStats.getUpdatesForDecreaseOf(SpaceStatisticType.ACTIVE_ASSIGNMENTS);
                    case ARCHIVED ->
                        spaceStats.getUpdatesForDecreaseOf(SpaceStatisticType.ARCHIVED_ASSIGNMENTS);
                    case PUBLISHED ->
                        spaceStats.getUpdatesForDecreaseOf(
                            SpaceStatisticType.PUBLISHED_ASSIGNMENTS);
                  };
              case AdvisorAdded ignored -> StatisticUpdates.ofEmpty();
              case AdvisorRemoved ignored -> StatisticUpdates.ofEmpty();
              case AssignmentProgressChanged ignored -> StatisticUpdates.ofEmpty();
              case AssignmentScoreChanged ignored -> StatisticUpdates.ofEmpty();
            });
  }

  @Override
  public void onFaqEvents(@Nonnull Space space, @Nonnull Set<FaqEvent> faqEvents) {
    onDomainEvents(
        space,
        faqEvents,
        faqEvent ->
            switch (faqEvent) {
              case FaqCreated faqCreated ->
                  faqCreated.drafted()
                      ? spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.DRAFTED_FAQS)
                      : spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.NOT_DRAFTED_FAQS);
              case FaqDraftedStatusChanged faqDraftedStatusChanged ->
                  faqDraftedStatusChanged.drafted()
                      ? spaceStats.getUpdatesForTransition(
                          SpaceStatisticType.NOT_DRAFTED_FAQS, SpaceStatisticType.DRAFTED_FAQS)
                      : spaceStats.getUpdatesForTransition(
                          SpaceStatisticType.DRAFTED_FAQS, SpaceStatisticType.NOT_DRAFTED_FAQS);
              case FaqTombstoned faqTombstoned ->
                  faqTombstoned.drafted()
                      ? spaceStats.getUpdatesForDecreaseOf(SpaceStatisticType.DRAFTED_FAQS)
                      : spaceStats.getUpdatesForDecreaseOf(SpaceStatisticType.NOT_DRAFTED_FAQS);
              case LabelAssignedToFaq ignored -> StatisticUpdates.ofEmpty();
              case LabelRemovedFromFaq ignored -> StatisticUpdates.ofEmpty();
            });
  }

  @Override
  public void onLabelEvents(@Nonnull Space space, @Nonnull Set<LabelEvent> labelEvents) {
    onDomainEvents(
        space,
        labelEvents,
        labelEvent ->
            switch (labelEvent) {
              case LabelCreated ignored ->
                  spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.LABELS);
              case LabelTombstoned ignored ->
                  spaceStats.getUpdatesForDecreaseOf(SpaceStatisticType.LABELS);
            });
  }

  @Override
  public void onRequestEvents(@Nonnull Space space, @Nonnull Set<RequestEvent> requestEvents) {
    onDomainEvents(
        space,
        requestEvents,
        requestEvent ->
            switch (requestEvent) {
              case TaskAssignmentRequested ignored ->
                  spaceStats.getUpdatesForTransition(
                      SpaceStatisticType.AVAILABLE_TASKS, SpaceStatisticType.REQUESTED_TASKS);
              case AssignmentProgressReviewRequested ignored -> StatisticUpdates.ofEmpty();
              case TeamJoinRequested ignored -> StatisticUpdates.ofEmpty();
              case TeamVerificationRequested ignored -> StatisticUpdates.ofEmpty();
              case RequestReviewed ignored -> StatisticUpdates.ofEmpty();
            });
  }

  @Override
  public void onSpaceMemberEvents(
      @Nonnull Space space, @Nonnull Set<SpaceMemberEvent> spaceMemberEvents) {
    onDomainEvents(
        space,
        spaceMemberEvents,
        spaceMemberEvent ->
            switch (spaceMemberEvent) {
              case SpaceMemberCreated ignored ->
                  spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.MEMBERS);
            });
  }

  @Override
  public void onTaskEvents(@Nonnull Space space, @Nonnull Set<TaskEvent> taskEvents) {
    onDomainEvents(
        space,
        taskEvents,
        taskEvent ->
            switch (taskEvent) {
              case TaskCreated taskCreated ->
                  taskCreated.drafted()
                      ? spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.DRAFTED_TASKS)
                      : spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.AVAILABLE_TASKS);
              case LabelAssignedToTask ignored -> StatisticUpdates.ofEmpty();
              case LabelRemovedFromTask ignored -> StatisticUpdates.ofEmpty();
              case TaskDrafted taskDrafted ->
                  switch (taskDrafted.previousStatus()) {
                    case AVAILABLE ->
                        spaceStats.getUpdatesForTransition(
                            SpaceStatisticType.AVAILABLE_TASKS, SpaceStatisticType.DRAFTED_TASKS);
                    case ASSIGNED ->
                        spaceStats.getUpdatesForTransition(
                            SpaceStatisticType.ASSIGNED_TASKS, SpaceStatisticType.DRAFTED_TASKS);
                    case DRAFTED ->
                        throw new IllegalStateException(
                            "Unexpected value: " + taskDrafted.previousStatus());
                  };
              case TaskUnDrafted taskUnDrafted ->
                  switch (taskUnDrafted.currentStatus()) {
                    case AVAILABLE ->
                        spaceStats.getUpdatesForTransition(
                            SpaceStatisticType.DRAFTED_TASKS, SpaceStatisticType.AVAILABLE_TASKS);
                    case ASSIGNED ->
                        spaceStats.getUpdatesForTransition(
                            SpaceStatisticType.DRAFTED_TASKS, SpaceStatisticType.ASSIGNED_TASKS);
                    case DRAFTED ->
                        throw new IllegalStateException(
                            "Unexpected value: " + taskUnDrafted.currentStatus());
                  };
            });
  }

  @Override
  public void onTeamEvents(@Nonnull Space space, @Nonnull Set<TeamEvent> teamEvents) {
    onDomainEvents(
        space,
        teamEvents,
        teamEvent ->
            switch (teamEvent) {
              case TeamCreated teamCreated ->
                  teamCreated.verified()
                      ? spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.VERIFIED_TEAMS)
                      : spaceStats.getUpdatesForIncreaseOf(SpaceStatisticType.UNVERIFIED_TEAMS);
              case TeamVerified ignored ->
                  spaceStats.getUpdatesForTransition(
                      SpaceStatisticType.UNVERIFIED_TEAMS, SpaceStatisticType.VERIFIED_TEAMS);
              case TeamTombstoned teamTombstoned ->
                  switch (teamTombstoned.status()) {
                    case UNVERIFIED ->
                        spaceStats.getUpdatesForDecreaseOf(SpaceStatisticType.UNVERIFIED_TEAMS);
                    case VERIFIED ->
                        spaceStats.getUpdatesForDecreaseOf(SpaceStatisticType.VERIFIED_TEAMS);
                    case ACTIVE ->
                        spaceStats.getUpdatesForDecreaseOf(SpaceStatisticType.ACTIVE_TEAMS);
                    case RETIRED ->
                        spaceStats.getUpdatesForDecreaseOf(SpaceStatisticType.RETIRED_TEAMS);
                  };
              case TeamDiscoverabilityChanged ignored -> StatisticUpdates.ofEmpty();
            });
  }

  private <D extends DomainEvent<I>, I extends EntityIdExt> void onDomainEvents(
      @Nonnull Space space,
      @Nonnull Set<D> domainEvents,
      @Nonnull Function<D, StatisticUpdates<SpaceStatisticType>> statUpdatesSupplier) {
    final var statUpdatesBuilder = StatisticUpdates.<SpaceStatisticType>newBuilder();
    for (D domainEvent : domainEvents) {
      statUpdatesBuilder.add(statUpdatesSupplier.apply(domainEvent));
    }
    updateStatistics(space, statUpdatesBuilder.build());
  }

  private void updateStatistics(
      @Nonnull Space space, @Nonnull StatisticUpdates<SpaceStatisticType> statisticUpdates) {
    statisticUpdates.forEach(
        update -> {
          final Integer statisticLimit = spaceStats.getLimitFor(update.statisticType());
          final int affectedCount =
              em.createQuery(
                      """
                      INSERT INTO SpaceStatistic(id, value)
                      VALUES(:id, :delta)
                      ON CONFLICT(id) DO
                      UPDATE
                        SET
                          value = value + :delta
                        WHERE :limit IS NULL
                          OR value + :delta <= :limit
                      """)
                  .setParameter(
                      "id", new SpaceStatisticId(space.getIdNonNull(), update.statisticType()))
                  .setParameter("delta", update.delta())
                  .setParameter("limit", statisticLimit)
                  .executeUpdate();
          if (statisticLimit != null && affectedCount == 0) {
            throw SpaceException.ofStatisticLimitReached(update.statisticType(), statisticLimit);
          }
        });
  }

  @Override
  protected @Nonnull EntityGraph<SpaceStatistic> toEntityGraph(
      @Nonnull Set<SpaceStatisticLoadableField> fieldsToLoad) {
    final EntityGraph<SpaceStatistic> graph = em.createEntityGraph(SpaceStatistic.class);
    for (SpaceStatisticLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case SPACE -> graph.addAttributeNode(SpaceStatistic_.space);
          };
    }
    return graph;
  }
}
