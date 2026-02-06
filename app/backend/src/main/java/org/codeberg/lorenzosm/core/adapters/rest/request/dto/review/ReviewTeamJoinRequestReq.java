/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto.review;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import org.codeberg.lorenzosm.core.application.dto.request.RequestReviewDecisionTypeDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TeamJoinRequestDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamJoinRequestRequestReviewCreation",
    description =
        "Payload to review a team join request. Type (case-sensitive) is: "
            + TeamJoinRequestDto.TYPE)
@JsonTypeName(TeamJoinRequestDto.TYPE)
public final class ReviewTeamJoinRequestReq extends ReviewRequestReq {

  // used by Jackson
  @JsonCreator
  ReviewTeamJoinRequestReq(RequestReviewDecisionTypeDto decisionType, String reasonOfDenial) {
    super(decisionType, reasonOfDenial);
  }
}
