/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityExistsException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.EntityExistsError;

// FIXME: [Clean Architecture] put in RequestException. This exists solely to aid the Rest layer
// (maps to 409).
public class RequestExistsException extends EntityExistsException {

  private RequestExistsException(@Nonnull RequestExistsError error, Serializable... args) {
    super(error, args);
  }

  public static @Nonnull RequestExistsException ofAlreadyPending() {
    return new RequestExistsException(RequestExistsError.REQUEST_ALREADY_PENDING);
  }

  public enum RequestExistsError implements EntityExistsError {
    REQUEST_ALREADY_PENDING("request.already_pending");

    private final String errorId;

    RequestExistsError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
