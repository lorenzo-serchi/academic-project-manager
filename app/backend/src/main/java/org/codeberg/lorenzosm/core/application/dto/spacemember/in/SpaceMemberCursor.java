/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.spacemember.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

public final class SpaceMemberCursor extends BaseCursor<SpaceMember> {

  private String lastName;
  private Instant joinedAt;

  public SpaceMemberCursor() {}

  public SpaceMemberCursor(long id, @Nullable String lastName, @Nullable Instant joinedAt) {
    super(id);
    this.lastName = lastName;
    this.joinedAt = joinedAt;
  }

  public @Nullable String getLastName() {
    return lastName;
  }

  public @Nullable Instant getJoinedAt() {
    return joinedAt;
  }
}
