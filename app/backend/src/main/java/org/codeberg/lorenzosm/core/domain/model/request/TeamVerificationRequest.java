/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

import static org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventFactory.teamVerificationRequested;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

@Entity
public class TeamVerificationRequest extends Request {

  @Embedded
  private TeamId teamId;

  protected TeamVerificationRequest() {}

  private TeamVerificationRequest(
      @Nonnull RequestId requestId,
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull TeamId teamId) {
    super(requestId, RequestType.TEAM_VERIFICATION, space, message, requester);
    this.teamId = teamId;
  }

  public static @Nonnull TeamVerificationRequest of(
      @Nonnull RequestId requestId,
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull TeamId teamId) {
    final TeamVerificationRequest request =
        new TeamVerificationRequest(requestId, space, message, requester, teamId);
    request.raiseEvent(
        teamVerificationRequested(
            requestId,
            space.getSpaceId(),
            space.getName(),
            message,
            requester.getUserId(),
            teamId));
    return request;
  }

  public @Nonnull TeamId getTeamId() {
    return teamId;
  }

  @Override
  public void accept(@Nonnull SpaceMember reviewer) {
    super.accept(reviewer);
  }
}
