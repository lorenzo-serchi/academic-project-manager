/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;

// FIXME: [Clean Architecture] put in RequestException. This exists solely to aid the Rest layer
// (maps to 404).
public class RequestNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "request.not_found";

  public RequestNotFoundException(@Nonnull RequestId requestId) {
    super(MESSAGE_ID, requestId.asString());
  }

  public RequestNotFoundException(@Nonnull String requestId) {
    super(MESSAGE_ID, requestId);
  }
}
