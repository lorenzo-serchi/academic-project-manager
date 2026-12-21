/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignmentprogressreview;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview.AssignmentProgressReviewLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview_;

@TransactionScoped
public class JpaAssignmentProgressReviewRepository
    extends JpaAbstractRepository<
        AssignmentProgressReview,
        AssignmentProgressReviewIdExt,
        AssignmentProgressReviewLoadableField>
    implements AssignmentProgressReviewRepository {

  @Inject
  public JpaAssignmentProgressReviewRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaAssignmentProgressReviewSpecificationMapper specificationMapper) {
    super(
        AssignmentProgressReview.class,
        AssignmentProgressReviewSpecification::progressReviewIdIs,
        // TODO [deletion] use tombstoned specification
        null,
        specificationMapper,
        jpaUtils,
        config,
        em);
  }

  @Override
  protected @Nonnull EntityGraph<AssignmentProgressReview> toEntityGraph(
      @Nonnull Set<AssignmentProgressReviewLoadableField> fieldsToLoad) {
    final EntityGraph<AssignmentProgressReview> graph =
        em.createEntityGraph(AssignmentProgressReview.class);
    for (AssignmentProgressReviewLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case ASSIGNMENT -> graph.addAttributeNode(AssignmentProgressReview_.assignment);
          };
    }
    return graph;
  }
}
