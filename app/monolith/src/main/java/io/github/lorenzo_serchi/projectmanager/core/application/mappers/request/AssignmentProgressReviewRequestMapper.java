/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers.request;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.AssignmentProgressReviewRequestDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review.AssignmentProgressReviewRequestReviewDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.AssignmentProgressReviewRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest;

// Quarkus specific annotation. This can simply be removed in a standard Jakarta EE environment.
// This is needed as the bean is instantiated manually.
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@ApplicationScoped
public final class AssignmentProgressReviewRequestMapper {

  private final RequestReviewMapper requestReviewMapper;

  @Inject
  public AssignmentProgressReviewRequestMapper(@Nonnull RequestReviewMapper requestReviewMapper) {
    this.requestReviewMapper = requestReviewMapper;
  }

  /**
   * <strong>Performance notes</strong>: {@code request} is expected to be loaded with its {@code
   * assignment} (and its {@code task}) and its {@code progressReview}.
   */
  @SuppressWarnings("unchecked")
  public <B extends RequestDto.Builder<B>> @Nonnull B toAppDtoBuilder(
      @Nonnull AssignmentProgressReviewRequest request) {
    return (B)
        AssignmentProgressReviewRequestDto.newBuilder()
            .assignmentId(request.getAssignment().getAssignmentId().toString())
            .taskTitle(request.getAssignment().getTask().getTitle().getText())
            .review(
                request.isReviewed()
                    ? requestReviewMapper
                        .mapCommonFieldsOfReview(
                            AssignmentProgressReviewRequestReviewDto.newBuilder()
                                .assignmentProgressReviewId(
                                    Objects.requireNonNull(request.getProgressReview())
                                        .getReviewId()
                                        .toString())
                                .updatedProgress(
                                    request
                                        .getProgressReview()
                                        .getUpdatedProgress()
                                        .getPercentage()),
                            request)
                        .build()
                    : null);
  }

  @SuppressWarnings("unchecked")
  public <B extends RequestDto.Builder<B>> @Nonnull B toAppDtoBuilder(
      @Nonnull AssignmentProgressReviewRequestEntityDto entityDto) {
    return (B)
        AssignmentProgressReviewRequestDto.newBuilder()
            .assignmentId(entityDto.assignmentId().toString())
            .taskTitle(entityDto.taskTitle().getText())
            .review(
                entityDto.reviewedAt() != null
                    ? requestReviewMapper
                        .mapCommonFieldsOfReview(
                            AssignmentProgressReviewRequestReviewDto.newBuilder()
                                .assignmentProgressReviewId(
                                    Objects.requireNonNull(entityDto.assignmentProgressReviewId())
                                        .toString())
                                .updatedProgress(
                                    Objects.requireNonNull(entityDto.updatedProgress())
                                        .getPercentage()),
                            entityDto)
                        .build()
                    : null);
  }
}
