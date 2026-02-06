/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public record GetUserQuery(@Nonnull UserId userId) {

  public GetUserQuery(@Nonnull UserId userId) {
    this.userId = Objects.requireNonNull(userId);
  }
}
