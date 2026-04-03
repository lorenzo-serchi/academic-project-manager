/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com> 
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.inbox.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.inbox.UpdateId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public record GetUpdateQuery(@Nonnull UpdateId updateId, @Nonnull UserId userId) {

  public GetUpdateQuery {
    Objects.requireNonNull(updateId);
    Objects.requireNonNull(userId);
  }
}
