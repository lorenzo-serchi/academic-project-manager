/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto.review;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import org.codeberg.lorenzosm.core.application.dto.request.RequestReviewDecisionTypeDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.TeamVerificationRequestDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamVerificationRequestRequestCreation",
    description =
        "Payload to review a team verification request. Type (case-sensitive) is: "
            + TeamVerificationRequestDto.TYPE)
@JsonTypeName(TeamVerificationRequestDto.TYPE)
public final class ReviewTeamVerificationRequestReq extends ReviewRequestReq {

  // used by Jackson
  @JsonCreator
  ReviewTeamVerificationRequestReq(
      RequestReviewDecisionTypeDto decisionType, String reasonOfDenial) {
    super(decisionType, reasonOfDenial);
  }
}
