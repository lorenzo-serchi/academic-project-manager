/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.user.User;

public final class UserCursor extends BaseCursor<User> {

  private String lastName;
  private Instant createdAt;

  public UserCursor() {}

  public UserCursor(long id, @Nullable String lastName, @Nullable Instant createdAt) {
    super(id);
    this.lastName = lastName;
    this.createdAt = createdAt;
  }

  public @Nullable String getLastName() {
    return lastName;
  }

  public @Nullable Instant getCreatedAt() {
    return createdAt;
  }
}
