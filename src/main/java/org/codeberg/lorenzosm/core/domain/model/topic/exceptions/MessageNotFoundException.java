/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.topic.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.topic.MessageId;

// FIXME: [Clean Architecture] put in MessageException. This exists solely to aid the Rest layer
// (maps to 404).
public class MessageNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "message.not_found";

  public MessageNotFoundException() {
    super(MESSAGE_ID);
  }

  public MessageNotFoundException(@Nonnull MessageId messageId) {
    super(MESSAGE_ID, messageId.asString());
  }
}
