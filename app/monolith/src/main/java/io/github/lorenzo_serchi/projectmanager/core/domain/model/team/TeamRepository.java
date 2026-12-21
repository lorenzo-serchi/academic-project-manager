/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team.TeamLoadableField;

public interface TeamRepository extends Repository<Team, TeamIdExt, TeamLoadableField> {

  void increaseTeamMembersCount(@Nonnull Team team, int teamMembersLimit);

  void decreaseTeamMembersCount(@Nonnull Team team);

  boolean getPublishingConsent(@Nonnull Team team);
}
