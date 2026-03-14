/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;

public final class ResourceCursor extends BaseCursor<Resource> {

  private String name;
  private Integer size;
  private Instant createdAt;

  public ResourceCursor() {}

  public ResourceCursor(
      long id, @Nullable String name, @Nullable Integer size, @Nullable Instant createdAt) {
    super(id);
    this.name = name;
    this.size = size;
    this.createdAt = createdAt;
  }

  public @Nullable String getName() {
    return name;
  }

  public @Nullable Integer getSize() {
    return size;
  }

  public @Nullable Instant getCreatedAt() {
    return createdAt;
  }
}
