/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.command.AssignmentProgressReviewCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.query.AssignmentProgressReviewFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.out.AssignmentProgressReviewDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.AssignmentProgressReviewMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentProgressReviewService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.AssignmentProgressReviewDomainService;

@Dependent
public class DefaultAssignmentProgressReviewService
    extends AbstractApplicationService<AssignmentProgressReview>
    implements AssignmentProgressReviewService {

  private final Clock clock;
  private final AssignmentRepository assignmentRepository;
  private final AssignmentProgressReviewRepository progressReviewRepository;
  private final AssignmentProgressReviewDomainService progressReviewDomainService;
  private final AssignmentProgressReviewEventPublisher eventPublisher;
  private final AssignmentProgressReviewMapper progressReviewMapper;

  @Inject
  DefaultAssignmentProgressReviewService(
      @Nonnull Clock clock,
      @Nonnull AssignmentProgressReviewRepository progressReviewRepository,
      @Nonnull AssignmentProgressReviewDomainService progressReviewDomainService,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull AssignmentProgressReviewEventPublisher eventPublisher,
      @Nonnull AssignmentProgressReviewMapper progressReviewMapper) {
    super(progressReviewRepository);
    this.clock = clock;
    this.progressReviewDomainService = progressReviewDomainService;
    this.assignmentRepository = assignmentRepository;
    this.progressReviewRepository = progressReviewRepository;
    this.eventPublisher = eventPublisher;
    this.progressReviewMapper = progressReviewMapper;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull AssignmentProgressReviewDto createAssignmentProgressReview(
      @Nonnull AssignmentProgressReviewCreationCommand creationCmd) {
    final Assignment assignment =
        assignmentRepository
            .loadById(creationCmd.assignmentId())
            .orElseThrow(() -> AssignmentException.ofNotFound(creationCmd.assignmentId()));

    final AssignmentProgressReview progressReview =
        progressReviewDomainService.createAssignmentProgressReview(
            assignment, creationCmd.message(), creationCmd.updatedProgress(), clock.instant());

    eventPublisher.publish(progressReview.extractDomainEvents());

    return progressReviewMapper.toAppDto(progressReview);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull AssignmentProgressReviewDto getProgressReview(
      @Nonnull AssignmentProgressReviewFetchQuery query) {
    final AssignmentProgressReview progressReview =
        progressReviewRepository
            .loadById(query.progressReviewId())
            .orElseThrow(
                () -> AssignmentProgressReviewException.ofNotFound(query.progressReviewId()));
    return progressReviewMapper.toAppDto(progressReview);
  }
}
