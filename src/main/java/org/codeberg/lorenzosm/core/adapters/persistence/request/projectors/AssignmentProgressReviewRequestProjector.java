/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.request.projectors;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.util.List;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.AssignmentProgressReviewRequestEntityDto;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.RequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.request.AssignmentProgressReviewRequest;
import org.codeberg.lorenzosm.core.domain.model.request.AssignmentProgressReviewRequest_;
import org.codeberg.lorenzosm.core.domain.model.request.Request;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
non-sealed class AssignmentProgressReviewRequestProjector extends AbstractRequestProjector {

  private static final String ASSIGNMENT_ID_ALIAS = "assignment_progress_review-assignment_id";

  @Override
  @Nonnull
  List<Selection<?>> project(@Nonnull Root<Request> request, @Nonnull CriteriaBuilder cb) {
    final Root<AssignmentProgressReviewRequest> assignmentProgressReviewRequest =
        cb.treat(request, AssignmentProgressReviewRequest.class);
    return List.of(
        assignmentProgressReviewRequest
            .get(AssignmentProgressReviewRequest_.assignmentId)
            .alias(ASSIGNMENT_ID_ALIAS));
  }

  @Override
  @Nonnull
  RequestEntityDto fromTuple(@Nonnull Tuple tuple) {
    final var requestEntityDto =
        AssignmentProgressReviewRequestEntityDto.newBuilder()
            .assignmentId(tuple.get(ASSIGNMENT_ID_ALIAS, AssignmentId.class));
    return super.fromTuple(requestEntityDto, tuple).build();
  }
}
