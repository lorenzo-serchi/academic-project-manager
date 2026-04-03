/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.inbox.exceptions;

import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;

// FIXME: [Clean Architecture] put in InboxException. This exists solely to aid the Rest layer
// (maps to 404).
public class InboxNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "inbox.not_found";

  public InboxNotFoundException() {
    super(MESSAGE_ID);
  }
}
