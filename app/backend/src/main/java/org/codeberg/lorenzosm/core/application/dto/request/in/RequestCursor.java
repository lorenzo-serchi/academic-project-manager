/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.request.Request;

public final class RequestCursor extends BaseCursor<Request> {

  private Instant createdAt;

  public RequestCursor() {}

  public RequestCursor(long id, @Nullable Instant createdAt) {
    super(id);
    this.createdAt = createdAt;
  }

  public @Nullable Instant getCreatedAt() {
    return createdAt;
  }
}
