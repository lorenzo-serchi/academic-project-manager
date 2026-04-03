/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.inbox.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

public class InboxException extends DomainException {

  public InboxException(@Nonnull InboxError inboxError, Serializable... args) {
    super(inboxError, args);
  }

  public static @Nonnull InboxException ofCannotUnmarkUpdateAsSeen() {
    return new InboxException(InboxError.CANNOT_UNMARK_UPDATE_AS_SEEN);
  }

  public enum InboxError implements DomainError {
    CANNOT_UNMARK_UPDATE_AS_SEEN("update.cannot_unmark_as_seen");

    private final String errorId;

    InboxError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
