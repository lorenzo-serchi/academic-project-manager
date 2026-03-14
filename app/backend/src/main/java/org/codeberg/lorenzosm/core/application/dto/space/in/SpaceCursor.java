/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.space.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

public final class SpaceCursor extends BaseCursor<Space> {

  private String name;
  private Instant createdAt;
  private Long membersCount;

  public SpaceCursor() {}

  public SpaceCursor(
      long id,
      @Nullable Double textSearchRelevance,
      @Nullable String textSearchQuery,
      @Nullable String name,
      @Nullable Instant createdAt,
      @Nullable Long membersCount) {
    super(id, textSearchRelevance, textSearchQuery);
    this.name = name;
    this.createdAt = createdAt;
    this.membersCount = membersCount;
  }

  public @Nullable String getName() {
    return name;
  }

  public @Nullable Instant getCreatedAt() {
    return createdAt;
  }

  public @Nullable Long getMembersCount() {
    return membersCount;
  }
}
