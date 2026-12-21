/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task;

import static io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage.emptyPage;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsNotTombstoned;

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
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.UnhandledOptionalFieldException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label.JpaLabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.TaskQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TaskEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task.TaskLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment.TaskLabelAssignmentId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task_;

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
    em.persist(taskLabelAssignment);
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
