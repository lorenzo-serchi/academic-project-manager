/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;

public record SpaceMemberFetchQuery(
    @Nonnull SpaceMemberIdExt spaceMemberId, @Nonnull SpaceMemberFetchOptions fetchOptions) {

  public SpaceMemberFetchQuery {
    Objects.requireNonNull(spaceMemberId);
    Objects.requireNonNull(fetchOptions);
  }
}
