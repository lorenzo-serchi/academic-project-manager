/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto.review;

import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.core.application.dto.request.RequestReviewDecisionTypeDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TaskAssignmentRequestDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskAssignmentRequestReviewCreation",
    description =
        "Payload to review a task assignment request. Type (case-sensitive) is: "
            + TaskAssignmentRequestDto.TYPE)
@JsonTypeName(TaskAssignmentRequestDto.TYPE)
public final class ReviewTaskAssignmentRequestReq extends ReviewRequestReq {

  @Schema(description = "User identifiers of the advisors to add to the assignment.")
  private final Set<String> advisorUserIds;

  ReviewTaskAssignmentRequestReq(
      RequestReviewDecisionTypeDto decisionType,
      String reasonOfDenial,
      Set<String> advisorUserIds) {
    super(decisionType, reasonOfDenial);
    this.advisorUserIds = advisorUserIds;
  }

  public @Nonnull Set<String> getAdvisorUserIds() {
    return advisorUserIds;
  }
}
