/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;

public record RequestFetchQuery(
    @Nonnull RequestIdExt requestId, @Nonnull RequestFetchOptions fetchOptions) {

  public RequestFetchQuery {
    Objects.requireNonNull(requestId);
    Objects.requireNonNull(fetchOptions);
  }
}
