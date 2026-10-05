/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.assignmentprogressreview;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.assignment.JpaAssignmentSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.ByAssignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.ByIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification.BySpace;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview_;

@ApplicationScoped
public class JpaAssignmentProgressReviewSpecificationMapper
    extends JpaBaseSpecificationMapper<AssignmentProgressReview, Long> {

  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaAssignmentProgressReviewSpecificationMapper(
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  @Override
  protected @Nonnull JpaSpecification<AssignmentProgressReview> toJpaSpecification(
      @Nonnull LeafSpecification<AssignmentProgressReview> spec) {
    if (spec instanceof AssignmentProgressReviewSpecification progressReviewSpecification) {
      return switch (progressReviewSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByAssignment byAssignment -> toJpa(byAssignment);
        case BySpace bySpace -> toJpa(bySpace);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<AssignmentProgressReview> toJpa(@Nonnull ByIdIn s) {
    return (progressReview, cb, ctx) ->
        progressReview.get(AssignmentProgressReview_.reviewId).in(s.ids());
  }

  private @Nonnull JpaSpecification<AssignmentProgressReview> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (progressReview, cb, ctx) ->
        cb.greaterThanOrEqualTo(
            progressReview.get(AssignmentProgressReview_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<AssignmentProgressReview> toJpa(@Nonnull ByCreatedBefore s) {
    return (progressReview, cb, ctx) ->
        cb.lessThan(progressReview.get(AssignmentProgressReview_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<AssignmentProgressReview> toJpa(@Nonnull ByAssignment s) {
    return (progressReview, cb, ctx) ->
        progressReview
            .get(AssignmentProgressReview_.assignment)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                    s.assignmentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<AssignmentProgressReview> toJpa(@Nonnull BySpace s) {
    return (progressReview, cb, ctx) ->
        ctx.join(progressReview, AssignmentProgressReview_.assignment)
            .get(Assignment_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }
}
