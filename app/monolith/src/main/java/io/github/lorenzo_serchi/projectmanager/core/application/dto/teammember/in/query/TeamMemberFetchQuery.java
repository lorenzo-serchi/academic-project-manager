/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;

public record TeamMemberFetchQuery(
    @Nonnull TeamMemberIdExt teamMemberId, @Nonnull TeamMemberFetchOptions fetchOptions) {

  public TeamMemberFetchQuery {
    Objects.requireNonNull(teamMemberId);
    Objects.requireNonNull(fetchOptions);
  }
}
