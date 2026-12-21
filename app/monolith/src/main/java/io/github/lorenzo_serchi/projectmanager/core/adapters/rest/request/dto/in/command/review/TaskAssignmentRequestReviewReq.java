/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review;

import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestReviewDecisionTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(
    name = "TaskAssignmentRequestReviewCreation",
    description =
        "Payload to review a task assignment request. Type (case-sensitive) is: "
            + RequestTypeDto.TASK_ASSIGNMENT_KEY)
@JsonTypeName(RequestTypeDto.TASK_ASSIGNMENT_KEY)
public final class TaskAssignmentRequestReviewReq extends RequestReviewReq {

  @Parameter(description = "User identifiers of the advisors to add to the assignment.")
  private final Set<String> advisorUserIds;

  TaskAssignmentRequestReviewReq(
      @Nonnull RequestReviewDecisionTypeDto decisionType,
      @Nullable String reasonOfDenial,
      @Nonnull Set<String> advisorUserIds) {
    super(decisionType, reasonOfDenial);
    this.advisorUserIds = advisorUserIds;
  }

  public @Nonnull Set<String> getAdvisorUserIds() {
    return Objects.requireNonNull(advisorUserIds);
  }
}
