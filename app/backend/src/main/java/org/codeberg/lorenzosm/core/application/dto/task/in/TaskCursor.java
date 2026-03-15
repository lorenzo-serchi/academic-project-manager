/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.task.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.task.Task;

public final class TaskCursor extends BaseCursor<Task> {

  private Instant modifiedAt;
  private String title;

  public TaskCursor() {}

  public TaskCursor(
      long id,
      @Nullable Double textSearchRelevance,
      @Nullable String textSearchQuery,
      @Nullable Instant modifiedAt,
      @Nullable String title) {
    super(id, textSearchRelevance, textSearchQuery);
    this.modifiedAt = modifiedAt;
    this.title = title;
  }

  public @Nullable Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nullable String getTitle() {
    return title;
  }
}
