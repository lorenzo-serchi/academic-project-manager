/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.UpdateIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public record InboxEntryFetchQuery(@Nonnull UpdateIdExt updateId, @Nonnull UserIdExt userId) {

  public InboxEntryFetchQuery {
    Objects.requireNonNull(updateId);
    Objects.requireNonNull(userId);
  }
}
