/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.request.projectors;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.JpaUserProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.AssignmentProgressReviewRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.RequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task_;

// Quarkus specific annotation. This can simply be removed in a standard Jakarta EE environment.
// This is needed as the bean is instantiated manually.
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@Dependent
non-sealed class AssignmentProgressReviewRequestProjector extends AbstractRequestProjector {

  private static final String ASSIGNMENT_ID_ALIAS = "assignmentProgressReviewRequest_assignmentId";
  private static final String TASK_TITLE_ALIAS = "assignmentProgressReviewRequest_taskTitle";
  private static final String ASSIGNMENT_PROGRESS_REVIEW_ID_ALIAS =
      "assignmentProgressReview_assignmentProgressReviewId";
  private static final String UPDATED_PROGRESS_ALIAS = "assignmentProgressReview_updatedProgress";

  private final EntityManager em;
  private final JpaUserProjectionBundle jpaUserProjectionBundle;

  @Inject
  AssignmentProgressReviewRequestProjector(
      @Nonnull EntityManager em, @Nonnull JpaUserProjectionBundle jpaUserProjectionBundle) {
    this.em = em;
    this.jpaUserProjectionBundle = jpaUserProjectionBundle;
  }

  @Override
  @Nonnull
  List<Selection<?>> projectAdditionalFields(
      @Nonnull Root<Request> request, @Nullable RequestListQuery query, @Nonnull JpaContext ctx) {
    final Root<AssignmentProgressReviewRequest> assignmentProgressReviewRequest =
        em.getCriteriaBuilder().treat(request, AssignmentProgressReviewRequest.class);

    final Join<AssignmentProgressReviewRequest, Assignment> requestAssignment =
        ctx.join(assignmentProgressReviewRequest, AssignmentProgressReviewRequest_.assignment);
    final Join<Assignment, Task> requestTask = ctx.join(requestAssignment, Assignment_.task);
    final Join<AssignmentProgressReviewRequest, AssignmentProgressReview> progressReview =
        ctx.join(assignmentProgressReviewRequest, AssignmentProgressReviewRequest_.progressReview);

    return List.of(
        requestAssignment.get(Assignment_.assignmentId).alias(ASSIGNMENT_ID_ALIAS),
        requestTask.get(Task_.title).alias(TASK_TITLE_ALIAS),
        progressReview
            .get(AssignmentProgressReview_.reviewId)
            .alias(ASSIGNMENT_PROGRESS_REVIEW_ID_ALIAS),
        progressReview.get(AssignmentProgressReview_.updatedProgress).alias(UPDATED_PROGRESS_ALIAS),
        assignmentProgressReviewRequest.get(AssignmentProgressReviewRequest_.assignment));
  }

  @Override
  @Nonnull
  RequestEntityDto toEntityDto(@Nonnull JpaAbstractBaseProjection proj, @Nonnull Tuple t) {
    final var requestEntityDto =
        AssignmentProgressReviewRequestEntityDto.newBuilder()
            .assignmentId(proj.get(ASSIGNMENT_ID_ALIAS, AssignmentIdExt.class, t))
            .taskTitle(proj.get(TASK_TITLE_ALIAS, TaskTitle.class, t))
            .assignmentProgressReviewId(
                proj.get(
                    ASSIGNMENT_PROGRESS_REVIEW_ID_ALIAS, AssignmentProgressReviewIdExt.class, t))
            .updatedProgress(proj.get(UPDATED_PROGRESS_ALIAS, AssignmentProgress.class, t));
    return super.toEntityDto(requestEntityDto, t, proj, jpaUserProjectionBundle).build();
  }
}
