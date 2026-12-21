/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestEventFactory.teamJoinRequested;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_TEAM_JOIN_REQUEST_REVIEWED_AT_REQUESTER_ID_TEAM_ID,
            columnNames = {"reviewed_at", "requester_id", "team_id"}))
public class TeamJoinRequest extends Request {

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Team team;

  private boolean publishingConsent;

  protected TeamJoinRequest() {}

  private TeamJoinRequest(
      @Nonnull RequestIdExt requestId,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Team team,
      boolean publishingConsent,
      @Nonnull Instant now) {
    super(requestId, RequestType.TEAM_JOIN, team.getSpace(), message, requester, now);
    this.team = Objects.requireNonNull(team);
    this.publishingConsent = publishingConsent;
  }

  /**
   * <strong>Performance note</strong>: {@code team} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull TeamJoinRequest of(
      @Nonnull RequestIdExt requestId,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Team team,
      boolean publishingConsent,
      @Nonnull Instant now) {
    final TeamJoinRequest request =
        new TeamJoinRequest(requestId, message, requester, team, publishingConsent, now);
    request.raiseEvent(teamJoinRequested(request, request.getCreatedAt()));
    return request;
  }

  public @Nonnull Team getTeam() {
    return team;
  }

  public boolean getPublishingConsent() {
    return publishingConsent;
  }

  /** <strong>Performance note</strong>: {@code requester} is expected to be loaded. */
  @Override
  public void accept(@Nonnull SpaceMember reviewer, @Nonnull Instant now) {
    super.accept(reviewer, now);
  }

  public enum TeamJoinRequestLoadableField implements EntityLoadableField {
    TEAM
  }
}
