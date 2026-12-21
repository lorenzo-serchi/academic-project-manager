/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.Join;
import java.time.Clock;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task.JpaTaskProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task.TaskEntityDtoPartial;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.team.JpaTeamProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentSortRule.AssignmentSortField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;

@ApplicationScoped
public class JpaAssignmentProjectionBundle
    implements JpaProjectionBundle<
        Assignment,
        AssignmentEntityDtoPartial,
        AssignmentCursor,
        JpaBasicProjection,
        AssignmentListOptionalField,
        AssignmentListQuery> {

  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "assignment_id";
  private static final String ASSIGNMENT_ID_ALIAS = "assignment_assignmentId";
  private static final String PROGRESS_ALIAS = "assignment_progress";
  private static final String ENDED_AT_ALIAS = "assignment_endedAt";
  private static final String SCORE_ALIAS = "assignment_score";
  private static final String STATUS_ALIAS = "assignment_status";
  private static final String LAST_ACTIVE_AT_ALIAS = "assignment_lastActiveAt";
  private static final String CREATED_AT_ALIAS = "assignment_createdAt";
  // optional fields
  private static final String SPACE_ID_ALIAS = "assignment_spaceId";
  private static final String SPACE_NAME_ALIAS = "assignment_spaceName";
  private static final String TEAM_ALIAS = "assignment_team";
  private static final String TASK_ALIAS = "assignment_task";

  private final Clock clock;
  private final JpaTeamProjectionBundle teamProjectionBundle;
  private final JpaTaskProjectionBundle taskProjectionBundle;

  public JpaAssignmentProjectionBundle(
      @Nonnull Clock clock,
      @Nonnull JpaTeamProjectionBundle teamProjectionBundle,
      @Nonnull JpaTaskProjectionBundle taskProjectionBundle) {
    this.clock = clock;
    this.teamProjectionBundle = teamProjectionBundle;
    this.taskProjectionBundle = taskProjectionBundle;
  }

  @Override
  public @Nonnull JpaProjector<
          Assignment, AssignmentListQuery, AssignmentListOptionalField, JpaBasicProjection>
      getProjector() {
    return (assignment, query, optionalFieldsJob, ctx) -> {
      // non-optional fields
      final var proj =
          JpaBasicProjection.newBuilder()
              .addSelections(
                  assignment.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  assignment.get(Assignment_.assignmentId).alias(ASSIGNMENT_ID_ALIAS),
                  assignment.get(Assignment_.progress).alias(PROGRESS_ALIAS),
                  assignment.get(Assignment_.score).alias(SCORE_ALIAS),
                  assignment.get(Assignment_.status).alias(STATUS_ALIAS),
                  assignment.get(Assignment_.lastActiveAt).alias(LAST_ACTIVE_AT_ALIAS),
                  assignment.get(Assignment_.createdAt).alias(CREATED_AT_ALIAS));
      // optional fields
      for (AssignmentListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
        switch (fieldToInclude) {
          case SPACE_ID -> {
            final Join<Assignment, Space> assignmentSpace = ctx.join(assignment, Assignment_.space);
            proj.addSelection(assignmentSpace.get(Space_.spaceId).alias(SPACE_ID_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case SPACE_NAME -> {
            final Join<Assignment, Space> assignmentSpace = ctx.join(assignment, Assignment_.space);
            proj.addSelection(assignmentSpace.get(Space_.name).alias(SPACE_NAME_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case TEAM -> {
            final Join<Assignment, Team> assignmentTeam = ctx.join(assignment, Assignment_.team);
            proj.addProjection(
                teamProjectionBundle.projectNonOptionalFields(assignmentTeam, ctx),
                teamProjectionBundle.getProjectionType(),
                TEAM_ALIAS);
          }
          case TASK -> {
            final Join<Assignment, Task> assignmentTask = ctx.join(assignment, Assignment_.task);
            proj.addProjection(
                taskProjectionBundle.projectNonOptionalFields(assignmentTask, ctx),
                taskProjectionBundle.getProjectionType(),
                TASK_ALIAS);
            optionalFieldsJob.setHandled(AssignmentListOptionalField.TASK);
          }
        }
      }
      return proj.build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<AssignmentEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) -> {
      final TaskEntityDtoPartial taskPartial =
          taskProjectionBundle.extractEntityDtoOrNull(
              proj.getOrNull(TASK_ALIAS, taskProjectionBundle.getProjectionType()), tuple);
      return new AssignmentEntityDtoPartial(
          // non-optional fields
          proj.get(DB_ID_ALIAS, Long.class, tuple),
          proj.get(ASSIGNMENT_ID_ALIAS, AssignmentIdExt.class, tuple),
          proj.get(PROGRESS_ALIAS, AssignmentProgress.class, tuple),
          proj.get(ENDED_AT_ALIAS, Instant.class, tuple),
          proj.get(SCORE_ALIAS, AssignmentScore.class, tuple),
          proj.get(STATUS_ALIAS, AssignmentStatus.class, tuple),
          proj.get(LAST_ACTIVE_AT_ALIAS, Instant.class, tuple),
          proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
          // optional fields
          proj.getOrNull(SPACE_ID_ALIAS, SpaceIdExt.class, tuple),
          proj.getOrNull(SPACE_NAME_ALIAS, SpaceName.class, tuple),
          teamProjectionBundle.extractEntityDtoOrNull(
              proj.getOrNull(TEAM_ALIAS, teamProjectionBundle.getProjectionType()), tuple),
          taskPartial != null ? taskPartial.toSummaryDto() : null);
    };
  }

  @Override
  public @Nonnull JpaCursorExtractor<AssignmentCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        AssignmentCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(PROGRESS_ALIAS, AssignmentProgress.class, tuple).getPercentage(),
                sortRules.getDirectionForFieldOrNull(AssignmentSortField.PROGRESS)),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(AssignmentSortField.ASSIGNED_AT)),
            FieldCursor.ofNullable(
                proj.get(LAST_ACTIVE_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(AssignmentSortField.LAST_ACTIVE_AT)),
            FieldCursor.ofNullable(
                proj.get(SCORE_ALIAS, AssignmentScore.class, tuple).getValue(),
                sortRules.getDirectionForFieldOrNull(AssignmentSortField.SCORE)),
            clock.instant());
  }
}
