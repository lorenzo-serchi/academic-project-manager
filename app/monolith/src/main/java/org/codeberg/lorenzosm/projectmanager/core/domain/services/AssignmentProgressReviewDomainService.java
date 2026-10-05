/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewFactory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.ProgressReviewMessage;

@ApplicationScoped
public class AssignmentProgressReviewDomainService {

  // Domain Assertions
  private static final DomainAssertion<Assignment> progressReviewCreation =
      (assignment, assertionBuilder) -> {
        if (assignment.isArchived()) {
          assertionBuilder.addException(
              AssignmentProgressReviewException::ofNotCreatableForArchivedAssignment);
        }
      };

  private final AssignmentProgressReviewRepository progressReviewRepository;

  @Inject
  AssignmentProgressReviewDomainService(
      @Nonnull AssignmentProgressReviewRepository progressReviewRepository) {
    this.progressReviewRepository = progressReviewRepository;
  }

  public @Nonnull AssignmentProgressReview createAssignmentProgressReview(
      @Nonnull Assignment assignment,
      @Nonnull ProgressReviewMessage message,
      @Nonnull AssignmentProgress updatedProgress,
      @Nonnull Instant now) {
    final AssignmentProgressReview progressReview =
        AssignmentProgressReviewFactory.initializeProgressReview(
            assignment, message, updatedProgress, now);
    assignment.changeProgress(updatedProgress, now);
    progressReviewRepository.add(progressReview);
    return progressReview;
  }

  public @Nonnull DomainAssertion<Assignment> getProgressReviewCreationAssertion() {
    return progressReviewCreation;
  }

  public @Nonnull DomainCapability canCreateProgressReview(@Nonnull Assignment assignment) {
    return DomainCapability.fromDomainAssertion(progressReviewCreation, assignment);
  }
}
