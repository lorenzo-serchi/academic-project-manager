/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.task;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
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
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskCursor;
import org.codeberg.lorenzosm.core.application.services.assignment.internal.AssignmentEntityDto;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.application.services.task.internal.TaskEntityDto;
import org.codeberg.lorenzosm.core.application.services.task.internal.TaskQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

@TransactionScoped
public class JpaTaskRepository extends JpaBaseRepository<Task, TaskCursor>
    implements TaskRepository, TaskQueryRepository {

  private final TaskProjector taskProjector;
  private final JpaTaskUtils taskUtils;

  @Inject
  public JpaTaskRepository(
      @Nonnull JpaTaskSpecificationMapper specificationMapper,
      @Nonnull JpaTaskSortRuleMapper sortRuleMapper,
      @Nonnull TaskProjector taskProjector,
      @Nonnull JpaTaskUtils taskUtils,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig repositoryConfig) {
    super(specificationMapper, sortRuleMapper, Task.class, em, repositoryConfig);
    this.taskProjector = taskProjector;
    this.taskUtils = taskUtils;
  }

  // TODO: [test]
  @Override
  public boolean isTaskCreatorLeaderOfTeam(@Nonnull TaskId taskId, @Nonnull TeamId teamId) {
    return em.createQuery("""
            SELECT COUNT(task)
            FROM Task task JOIN task.creator tc
            WHERE task.taskId = :taskId AND EXISTS (
              SELECT COUNT(team)
              FROM Team team JOIN team.members tm
              WHERE team.teamId =: teamId AND tm.leader = TRUE
            )
            """, Long.class)
        .setParameter("taskId", taskId)
        .setParameter("teamId", teamId)
        .getSingleResult()
        > 0;
  }

  @Override
  public Optional<Task> findById(
      @Nonnull TaskId taskId, @Nonnull EntityLoadStrategy<Task> loadStrategy) {
    final TypedQuery<Task> q =
        em.createQuery("""
                SELECT t
                FROM Task t
                WHERE t.taskId = :taskId
                """, Task.class)
            .setParameter("taskId", taskId);
    Task task = null;
    try {
      task = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(task);
  }

  @Override
  public Optional<Task> findByAssignment(
      @Nonnull AssignmentId assignmentId, @Nonnull EntityLoadStrategy<Task> loadStrategy) {
    final TypedQuery<Task> q =
        em.createQuery("""
                SELECT t
                FROM Assignment a JOIN a.task
                WHERE a.assignmentId = :assignmentId
                """, Task.class)
            .setParameter("assignmentId", assignmentId);
    Task task = null;
    try {
      task = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(task);
  }

  @Override
  public boolean existsByTitle(@Nonnull TaskTitle title) {
    return em.createQuery("""
            SELECT COUNT(t)
            FROM Task t
            WHERE t.title = :title
            """, Long.class)
        .setParameter("title", title)
        .getSingleResult()
        > 0;
  }

  @Override
  public @Nonnull CursoredPage<TaskEntityDto> findAll(
      @Nonnull Query<Task, TaskCursor> query,
      int statementSummaryHeadlineMaxWords,
      int statementSummaryCutoff) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    // fetch the page of tasks with a partial projection (mitigates cartesian explosion)
    final CriteriaQuery<TaskEntityDtoPartial> cq = cb.createQuery(TaskEntityDtoPartial.class);
    final Root<Task> task = cq.from(Task.class);
    cq.select(
        taskProjector.project(
            task,
            statementSummaryHeadlineMaxWords,
            statementSummaryCutoff,
            query.textSearchQuery(),
            cb));
    final CursoredPage<TaskEntityDtoPartial> tasksPartial =
        super.findAll(
            task,
            query,
            cq,
            t ->
                new TaskCursor(
                    t.id,
                    t.textSearchRelevance,
                    query.textSearchQuery(),
                    t.modifiedAt,
                    t.title.getText()));

    // fetch the labels
    final Set<Long> taskIds =
        tasksPartial.getData().stream().map(TaskEntityDtoPartial::id).collect(Collectors.toSet());
    final Map<Long, Set<LabelEntityDto>> taskLabels = taskUtils.getTaskLabels(taskIds, em);

    // fetch the (existing) assignments (and leader user information in another query)
    final Set<Long> assignmentIds =
        tasksPartial.getData().stream()
            .map(TaskEntityDtoPartial::assignmentId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    final Map<Long, AssignmentEntityDto> taskAssignments =
        taskUtils.getTaskAssignments(assignmentIds, em);

    // build the complete page
    final List<TaskEntityDto> tasks = new ArrayList<>();
    for (TaskEntityDtoPartial taskPartial : tasksPartial.getData()) {
      final Set<LabelEntityDto> labels = taskLabels.get(taskPartial.id);
      final AssignmentEntityDto assignment = taskAssignments.get(taskPartial.id);
      tasks.add(
          new TaskEntityDto(
              taskPartial.id,
              taskPartial.taskId,
              taskPartial.title,
              taskPartial.statementSummary,
              taskPartial.drafted,
              taskPartial.createdAt,
              assignment,
              taskPartial.spaceId,
              taskPartial.spaceName,
              labels != null ? labels : emptySet()));
    }

    return CursoredPage.<TaskEntityDto>newBuilder()
        .data(tasks)
        .nextCursor(tasksPartial.nextCursor())
        .build();
  }

  /** A partial task projection with basic fields and including only the DB id of the assignment. */
  public record TaskEntityDtoPartial(
      @Nonnull Long id,
      @Nonnull TaskId taskId,
      @Nonnull TaskTitle title,
      @Nonnull String statementSummary,
      @Nonnull Boolean drafted,
      @Nonnull Instant createdAt,
      @Nonnull Instant modifiedAt,
      @Nullable Long assignmentId,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull Double textSearchRelevance)
      implements EntityDto {}
}
