/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.inbox.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.inbox.UpdateId;

// FIXME: [Clean Architecture] put in InboxException. This exists solely to aid the Rest layer
// (maps to 404).
public class UpdateNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "update.not_found";

  public UpdateNotFoundException(@Nonnull UpdateId updateId) {
    super(MESSAGE_ID, updateId.asString());
  }

  public UpdateNotFoundException(@Nonnull String updateId) {
    super(MESSAGE_ID, updateId);
  }
}
