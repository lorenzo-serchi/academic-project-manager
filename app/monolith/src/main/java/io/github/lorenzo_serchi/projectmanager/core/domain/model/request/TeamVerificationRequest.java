/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestEventFactory.teamVerificationRequested;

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
            name = DbConstraints.UQ_TEAM_VERIFICATION_REQUEST_REVIEWED_AT_TEAM_ID,
            columnNames = {"reviewed_at", "team_id"}))
public class TeamVerificationRequest extends Request {

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Team team;

  protected TeamVerificationRequest() {}

  private TeamVerificationRequest(
      @Nonnull RequestIdExt requestId,
      @Nonnull Team team,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Instant now) {
    super(requestId, RequestType.TEAM_VERIFICATION, team.getSpace(), message, requester, now);
    this.team = Objects.requireNonNull(team);
  }

  /**
   * <strong>Performance note</strong>: the {@code team} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull TeamVerificationRequest of(
      @Nonnull RequestIdExt requestId,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Team team,
      @Nonnull Instant now) {
    final TeamVerificationRequest request =
        new TeamVerificationRequest(requestId, team, message, requester, now);
    request.raiseEvent(teamVerificationRequested(request, request.getCreatedAt()));
    return request;
  }

  public @Nonnull Team getTeam() {
    return team;
  }

  /** <strong>Performance note</strong>: {@code requester} is expected to be loaded. */
  @Override
  public void accept(@Nonnull SpaceMember reviewer, @Nonnull Instant now) {
    super.accept(reviewer, now);
  }

  public enum TeamVerificationRequestLoadableField implements EntityLoadableField {
    TEAM
  }
}
