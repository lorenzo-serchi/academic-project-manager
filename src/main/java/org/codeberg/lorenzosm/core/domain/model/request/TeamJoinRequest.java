/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

import static org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventFactory.teamJoinRequested;

import jakarta.annotation.Nonnull;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId_;

@Entity
public class TeamJoinRequest extends Request {

  @Embedded
  @AttributeOverride(name = TeamId_.ID, column = @Column(name = "team_id_ext"))
  private @NotNull TeamId teamId;

  private boolean publishingConsent;

  protected TeamJoinRequest() {}

  private TeamJoinRequest(
      @Nonnull RequestId requestId,
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull TeamId teamId,
      boolean publishingConsent) {
    super(requestId, RequestType.TEAM_JOIN, space, message, requester);
    this.teamId = teamId;
    this.publishingConsent = publishingConsent;
  }

  public static @Nonnull TeamJoinRequest of(
      @Nonnull RequestId requestId,
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull TeamId teamId,
      boolean publishingConsent) {
    final TeamJoinRequest request =
        new TeamJoinRequest(requestId, space, message, requester, teamId, publishingConsent);
    request.raiseEvent(
        teamJoinRequested(
            requestId,
            space.getSpaceId(),
            space.getName(),
            message,
            requester.getUserId(),
            teamId,
            publishingConsent));
    return request;
  }

  public @Nonnull TeamId getTeamId() {
    return teamId;
  }

  public boolean getPublishingConsent() {
    return publishingConsent;
  }

  @Override
  public void accept(@Nonnull SpaceMember reviewer) {
    super.accept(reviewer);
  }
}
