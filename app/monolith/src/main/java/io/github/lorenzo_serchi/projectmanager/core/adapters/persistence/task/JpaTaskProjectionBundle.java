/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment.JpaAssignmentProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskSortRule.TaskSortField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatement_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task_;

@ApplicationScoped
public class JpaTaskProjectionBundle
    implements JpaProjectionBundle<
        Task,
        TaskEntityDtoPartial,
        TaskCursor,
        JpaTaskProjection,
        TaskListOptionalField,
        TaskListQuery> {

  private static final TypeRef<JpaTaskProjection> PROJECTION_TYPE =
      new TypeRef<JpaTaskProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "task_id";
  private static final String TASK_ID_ALIAS = "task_taskId";
  private static final String TITLE_ALIAS = "task_title";
  private static final String STATEMENT_SUMMARY_ALIAS = "task_statementSummary";
  private static final String STATUS_ALIAS = "task_status";
  private static final String CREATED_AT_ALIAS = "task_createdAt";
  private static final String MODIFIED_AT_ALIAS = "task_modifiedAt";
  private static final String PENDING_REQUESTS_COUNT_ALIAS = "task_pendingRequestsCount";
  // optional fields
  private static final String CREATOR_ALIAS = "task_creator";
  private static final String ASSIGNMENT_ALIAS = "task_assignment";
  private static final String SPACE_ID_ALIAS = "task_spaceId";
  private static final String SPACE_NAME_ALIAS = "task_spaceName";
  private static final String TEXT_SEARCH_QUERY_RELEVANCE_ALIAS = "task_textSearchQueryRelevance";

  private final Clock clock;
  private final JpaUtils jpaUtils;
  private final JpaSpaceMemberProjectionBundle spaceMemberProjectionBundle;
  private final JpaAssignmentProjectionBundle assignmentProjectionBundle;

  @Inject
  public JpaTaskProjectionBundle(
      @Nonnull Clock clock,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaSpaceMemberProjectionBundle spaceMemberProjectionBundle,
      @Nonnull JpaAssignmentProjectionBundle assignmentProjectionBundle) {
    this.clock = clock;
    this.jpaUtils = jpaUtils;
    this.spaceMemberProjectionBundle = spaceMemberProjectionBundle;
    this.assignmentProjectionBundle = assignmentProjectionBundle;
  }

  @Override
  public @Nonnull JpaProjector<Task, TaskListQuery, TaskListOptionalField, JpaTaskProjection>
      getProjector() {
    return (task, query, optionalFieldsJob, ctx) -> {
      // TODO [refactor] use a Null Object Pattern instead
      final String textSearchQuery;
      final HeadlineOptions statementHeadlineOptions;
      final Integer statementSummaryCutoff;
      if (query != null) {
        textSearchQuery = query.textSearchQuery();
        statementHeadlineOptions = query.statementHeadlineOptions();
        statementSummaryCutoff = query.statementSummaryCutoff();
      } else {
        textSearchQuery = null;
        statementHeadlineOptions = null;
        statementSummaryCutoff = null;
      }

      // non-optional fields
      final var proj =
          JpaTaskProjection.newBuilder(textSearchQuery)
              .addSelections(
                  task.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  task.get(Task_.taskId).alias(TASK_ID_ALIAS),
                  task.get(Task_.title).alias(TITLE_ALIAS),
                  textSearchQuery != null
                      ? jpaUtils
                          .highlightMatchingText(
                              task.get(Task_.statement).get(TaskStatement_.statementText),
                              textSearchQuery,
                              statementHeadlineOptions)
                          .alias(STATEMENT_SUMMARY_ALIAS)
                      : jpaUtils
                          .truncateWithEllipsis(
                              task.get(Task_.statement).get(TaskStatement_.statementText),
                              statementSummaryCutoff)
                          .alias(STATEMENT_SUMMARY_ALIAS),
                  task.get(Task_.status).alias(STATUS_ALIAS),
                  task.get(Task_.createdAt).alias(CREATED_AT_ALIAS),
                  task.get(Task_.modifiedAt).alias(MODIFIED_AT_ALIAS),
                  task.get(Task_.pendingRequestsCount).alias(PENDING_REQUESTS_COUNT_ALIAS));

      // optional fields
      for (TaskListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
        switch (fieldToInclude) {
          case CREATOR -> {
            final Join<Task, SpaceMember> taskCreator = ctx.join(task, Task_.creator);
            proj.addProjection(
                spaceMemberProjectionBundle.projectIncludingFields(
                    taskCreator, ctx, Set.of(SpaceMemberListOptionalField.USER)),
                spaceMemberProjectionBundle.getProjectionType(),
                CREATOR_ALIAS);
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case ASSIGNMENT -> {
            final Join<Task, Assignment> taskAssignment = ctx.join(task, Task_.assignment);
            proj.addProjection(
                assignmentProjectionBundle.projectNonOptionalFields(taskAssignment, ctx),
                assignmentProjectionBundle.getProjectionType(),
                ASSIGNMENT_ALIAS);
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case SPACE_ID -> {
            proj.addSelection(
                ctx.join(task, Task_.space).get(Space_.spaceId).alias(SPACE_ID_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case SPACE_NAME -> {
            proj.addSelection(ctx.join(task, Task_.space).get(Space_.name).alias(SPACE_NAME_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
        }
      }

      // fields for cursor
      if (textSearchQuery != null) {
        proj.addSelection(
            jpaUtils
                .textSearchQueryRelevance(task.get(Task_.searchVector), textSearchQuery)
                .alias(TEXT_SEARCH_QUERY_RELEVANCE_ALIAS));
      }

      return proj.build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaTaskProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<TaskEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new TaskEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(TASK_ID_ALIAS, TaskIdExt.class, tuple),
            proj.get(TITLE_ALIAS, TaskTitle.class, tuple),
            proj.get(STATEMENT_SUMMARY_ALIAS, String.class, tuple),
            proj.get(STATUS_ALIAS, TaskStatus.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            proj.get(MODIFIED_AT_ALIAS, Instant.class, tuple),
            proj.get(PENDING_REQUESTS_COUNT_ALIAS, Short.class, tuple),
            // optional fields
            spaceMemberProjectionBundle.extractEntityDtoOrNull(
                proj.getOrNull(CREATOR_ALIAS, spaceMemberProjectionBundle.getProjectionType()),
                tuple),
            assignmentProjectionBundle.extractEntityDtoOrNull(
                proj.getOrNull(ASSIGNMENT_ALIAS, assignmentProjectionBundle.getProjectionType()),
                tuple),
            proj.getOrNull(SPACE_ID_ALIAS, SpaceIdExt.class, tuple),
            proj.getOrNull(SPACE_NAME_ALIAS, SpaceName.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<TaskCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        TaskCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.getOrNull(TEXT_SEARCH_QUERY_RELEVANCE_ALIAS, Double.class, tuple),
                sortRules.getDirectionForSimilarityOrNull()),
            FieldCursor.ofNullable(
                proj.get(MODIFIED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(TaskSortField.MODIFIED_AT)),
            FieldCursor.ofNullable(
                proj.get(TITLE_ALIAS, TaskTitle.class, tuple).getText(),
                sortRules.getDirectionForFieldOrNull(TaskSortField.TITLE)),
            FieldCursor.ofNullable(
                proj.get(PENDING_REQUESTS_COUNT_ALIAS, Short.class, tuple),
                sortRules.getDirectionForFieldOrNull(TaskSortField.PENDING_REQUESTS)),
            clock.instant());
  }
}
