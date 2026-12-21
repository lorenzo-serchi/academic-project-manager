/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public record UserFetchQuery(@Nonnull UserIdExt userId, @Nonnull UserFetchOptions fetchOptions) {

  public UserFetchQuery {
    Objects.requireNonNull(userId);
    Objects.requireNonNull(fetchOptions);
  }
}
