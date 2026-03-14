/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.label.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.label.Label;

public final class LabelCursor extends BaseCursor<Label> {

  private String name;
  private Instant createdAt;

  public LabelCursor() {}

  public LabelCursor(long id, @Nullable String name, @Nullable Instant createdAt) {
    super(id);
    this.name = name;
    this.createdAt = createdAt;
  }

  public @Nullable String getName() {
    return name;
  }

  public @Nullable Instant getCreatedAt() {
    return createdAt;
  }
}
