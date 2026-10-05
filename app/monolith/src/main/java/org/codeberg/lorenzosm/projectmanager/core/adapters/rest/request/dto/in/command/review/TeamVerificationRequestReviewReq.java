/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.review;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.RequestReviewDecisionTypeDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.RequestTypeDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamVerificationRequestRequestCreation",
    description =
        "Payload to review a team verification request. Type (case-sensitive) is: "
            + RequestTypeDto.TEAM_VERIFICATION_KEY)
@JsonTypeName(RequestTypeDto.TEAM_VERIFICATION_KEY)
public final class TeamVerificationRequestReviewReq extends RequestReviewReq {

  @JsonCreator
  TeamVerificationRequestReviewReq(
      @Nonnull RequestReviewDecisionTypeDto decisionType, @Nullable String reasonOfDenial) {
    super(decisionType, reasonOfDenial);
  }
}
