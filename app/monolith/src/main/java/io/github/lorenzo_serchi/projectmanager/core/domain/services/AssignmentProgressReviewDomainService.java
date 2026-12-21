/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.ProgressReviewMessage;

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
