/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public record InboxEntryFetchQuery(@Nonnull UpdateIdExt updateId, @Nonnull UserIdExt userId) {

  public InboxEntryFetchQuery {
    Objects.requireNonNull(updateId);
    Objects.requireNonNull(userId);
  }
}
