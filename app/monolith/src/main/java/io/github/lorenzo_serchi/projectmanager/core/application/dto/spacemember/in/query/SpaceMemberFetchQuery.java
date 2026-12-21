/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;

public record SpaceMemberFetchQuery(
    @Nonnull SpaceMemberIdExt spaceMemberId, @Nonnull SpaceMemberFetchOptions fetchOptions) {

  public SpaceMemberFetchQuery {
    Objects.requireNonNull(spaceMemberId);
    Objects.requireNonNull(fetchOptions);
  }
}
