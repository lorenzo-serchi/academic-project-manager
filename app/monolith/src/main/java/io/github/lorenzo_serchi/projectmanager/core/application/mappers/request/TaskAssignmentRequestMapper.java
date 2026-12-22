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
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.TaskAssignmentRequestDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.review.TaskAssignmentRequestReviewDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.TaskAssignmentRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest;

// Quarkus specific annotation. This can simply be removed in a standard Jakarta EE environment.
// This is needed as the bean is instantiated manually.
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@ApplicationScoped
public final class TaskAssignmentRequestMapper {

  private final RequestReviewMapper requestReviewMapper;

  @Inject
  public TaskAssignmentRequestMapper(@Nonnull RequestReviewMapper requestReviewMapper) {
    this.requestReviewMapper = requestReviewMapper;
  }

  /**
   * <strong>Performance notes</strong>: {@code request} is expected to be loaded with its {@code
   * team}, {@code task}, and {@code assignment}.
   */
  @SuppressWarnings("unchecked")
  public <B extends RequestDto.Builder<B>> @Nonnull B toAppDtoBuilder(
      @Nonnull TaskAssignmentRequest request) {
    return (B)
        TaskAssignmentRequestDto.newBuilder()
            .teamId(request.getTeam().getTeamId().toString())
            .taskId(request.getTask().getTaskId().toString())
            .taskTitle(request.getTask().getTitle().getText())
            .review(
                request.isReviewed()
                    ? requestReviewMapper
                        .mapCommonFieldsOfReview(
                            TaskAssignmentRequestReviewDto.newBuilder()
                                .assignmentId(
                                    Objects.requireNonNull(request.getAssignment())
                                        .getAssignmentId()
                                        .toString()),
                            request)
                        .build()
                    : null);
  }

  @SuppressWarnings("unchecked")
  public <B extends RequestDto.Builder<B>> @Nonnull B toAppDtoBuilder(
      @Nonnull TaskAssignmentRequestEntityDto entityDto) {
    return (B)
        TaskAssignmentRequestDto.newBuilder()
            .teamId(entityDto.teamId().toString())
            .taskId(entityDto.taskId().toString())
            .taskTitle(entityDto.taskTitle().getText())
            .review(
                entityDto.reviewedAt() != null
                    ? requestReviewMapper
                        .mapCommonFieldsOfReview(
                            TaskAssignmentRequestReviewDto.newBuilder()
                                .assignmentId(
                                    Objects.requireNonNull(entityDto.assignmentId()).toString()),
                            entityDto)
                        .build()
                    : null);
  }
}
