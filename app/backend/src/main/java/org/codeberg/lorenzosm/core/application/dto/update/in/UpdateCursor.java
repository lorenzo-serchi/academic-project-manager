/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;

public final class UpdateCursor extends BaseCursor<Update> {

  private Instant createdAt;

  public UpdateCursor() {}

  public UpdateCursor(long id, @Nullable Instant createdAt) {
    super(id);
    this.createdAt = createdAt;
  }

  public @Nullable Instant getCreatedAt() {
    return createdAt;
  }
}
