/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.task;

import static org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage.emptyPage;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelSpecification.labelIsNotTombstoned;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Join;
import jakarta.transaction.TransactionScoped;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.UnhandledOptionalFieldException;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.label.JpaLabelRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.task.in.query.TaskListOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.task.in.query.TaskListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.TaskQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.LabelEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TaskEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task.TaskLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskLabelAssignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskLabelAssignment.TaskLabelAssignmentId;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskLabelAssignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task_;

@TransactionScoped
public class JpaTaskRepository extends JpaAbstractRepository<Task, TaskIdExt, TaskLoadableField>
    implements TaskRepository, TaskQueryRepository {

  private final JpaTaskSpecificationMapper specificationMapper;
  private final JpaTaskSortRuleMapper sortRuleMapper;
  private final JpaTaskProjectionBundle defaultProjectionBundle;
  private final JpaLabelRepository jpaLabelRepository;

  @Inject
  public JpaTaskRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaTaskSpecificationMapper specificationMapper,
      @Nonnull JpaTaskSortRuleMapper sortRuleMapper,
      @Nonnull JpaTaskProjectionBundle defaultProjectionBundle,
      @Nonnull JpaLabelRepository jpaLabelRepository) {
    super(
        Task.class,
        TaskSpecification::taskIdIs,
        TaskSpecification::taskIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.jpaLabelRepository = jpaLabelRepository;
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
  }

  @Override
  public @Nonnull CursoredPage<TaskEntityDto> findAll(@Nonnull TaskListQuery query) {
    final var optionalFieldsJob = OptionalFieldsJob.from(query).build();

    // fetch the page of tasks with a partial projection
    final CursoredPage<TaskEntityDtoPartial> partialTasksPage =
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            optionalFieldsJob,
            Task.class);

    // fetch missing data
    final Set<Long> taskDbIds = partialTasksPage.getFieldSet(TaskEntityDtoPartial::id);
    Map<Long, CursoredPage<LabelEntityDto>> taskLabelsMap = null;
    for (TaskListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
      switch (fieldToInclude) {
        case LABELS ->
            taskLabelsMap =
                jpaLabelRepository.findAllGroupedByEntity(
                    Task.class,
                    taskDbIds,
                    (task, ctx) -> {
                      final Join<Task, TaskLabelAssignment> labelAssignments =
                          ctx.join(task, Task_.labelAssignments);
                      return ctx.join(labelAssignments, TaskLabelAssignment_.label);
                    },
                    labelIsNotTombstoned(),
                    query.labelsSortRules(),
                    query.labelsLimit());
        default -> throw new UnhandledOptionalFieldException(fieldToInclude);
      }
    }

    // build the complete page
    return toCompletePage(partialTasksPage, taskLabelsMap);
  }

  @Override
  protected @Nonnull EntityGraph<Task> toEntityGraph(@Nonnull Set<TaskLoadableField> fieldsToLoad) {
    final EntityGraph<Task> graph = em.createEntityGraph(Task.class);
    for (TaskLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case LABELS ->
                graph
                    .addElementSubgraph(Task_.labelAssignments)
                    .addAttributeNode(TaskLabelAssignment_.label);
            case SPACE -> graph.addAttributeNode(Task_.space);
            case CREATOR -> graph.addAttributeNode(Task_.creator);
            case CREATOR_USER ->
                graph.addSubgraph(Task_.creator).addAttributeNode(SpaceMember_.user);
            case ASSIGNMENT -> graph.addAttributeNode(Task_.assignment);
            case ASSIGNMENT_TEAM ->
                graph.addSubgraph(Task_.assignment).addAttributeNode(Assignment_.team);
          };
    }
    return graph;
  }

  private @Nonnull CursoredPage<TaskEntityDto> toCompletePage(
      @Nonnull CursoredPage<TaskEntityDtoPartial> tasksPartialPage,
      @Nullable Map<Long, CursoredPage<LabelEntityDto>> taskLabelsMap) {
    return CursoredPage.mappingFrom(
        tasksPartialPage,
        taskPartial ->
            taskPartial
                .toCompleteDtoBuilder()
                .creator(
                    taskPartial.creator() != null
                        ? taskPartial
                            .creator()
                            .toCompleteDtoBuilder()
                            .user(
                                Objects.requireNonNull(taskPartial.creator().user()).toSummaryDto())
                            .build()
                        : null)
                .assignment(
                    taskPartial.assignment() != null
                        ? taskPartial.assignment().toSummaryDto()
                        : null)
                .spaceId(taskPartial.spaceId())
                .spaceName(taskPartial.spaceName())
                .labels(
                    taskLabelsMap != null
                        ? taskLabelsMap.get(taskPartial.id()) != null
                            ? taskLabelsMap.get(taskPartial.id())
                            : emptyPage()
                        : null)
                .build());
  }

  @Override
  public void addTaskLabelAssignment(
      @Nonnull TaskLabelAssignment taskLabelAssignment, int labelsLimit) {
    jpaUtils.add(taskLabelAssignment);
    final int affectedCount =
        em.createQuery(
                """
                UPDATE Task t
                SET t.labelsCount = t.labelsCount + 1
                WHERE t.labelsCount + 1 <= :labelsLimit
                """)
            .setParameter("labelsLimit", labelsLimit)
            .executeUpdate();
    if (affectedCount == 0) {
      throw TaskException.ofLabelsLimitReached(labelsLimit);
    }
  }

  @Override
  public void removeTaskLabelAssignment(@Nonnull Task task, @Nonnull Label label) {
    final int affectedCount =
        em.createQuery("DELETE FROM TaskLabelAssignment a WHERE a.id = :taskLabelAssignmentId")
            .setParameter(
                "taskLabelAssignmentId",
                new TaskLabelAssignmentId(task.getIdNonNull(), label.getIdNonNull()))
            .executeUpdate();
    if (affectedCount > 0) {
      em.createQuery("UPDATE Task t SET t.labelsCount = t.labelsCount - 1").executeUpdate();
    }
  }
}
