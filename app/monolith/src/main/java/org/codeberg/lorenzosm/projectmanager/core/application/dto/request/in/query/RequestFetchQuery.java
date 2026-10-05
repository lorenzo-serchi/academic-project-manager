/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;

public record RequestFetchQuery(
    @Nonnull RequestIdExt requestId, @Nonnull RequestFetchOptions fetchOptions) {

  public RequestFetchQuery {
    Objects.requireNonNull(requestId);
    Objects.requireNonNull(fetchOptions);
  }
}
