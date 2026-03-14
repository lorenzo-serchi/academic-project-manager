/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import java.util.List;

public class RestException extends RuntimeException {

  private final RestError restError;
  private final List<Serializable> args;

  private RestException(@Nonnull RestError restError, @Nonnull Serializable... args) {
    this.restError = restError;
    this.args = List.of(args);
  }

  public static @Nonnull RestException ofImmutableField(@Nonnull String fieldName) {
    return new RestException(RestError.IMMUTABLE_FIELD, fieldName);
  }

  public static @Nonnull RestException ofMandatoryField(@Nonnull String fieldName) {
    return new RestException(RestError.MANDATORY_FIELD, fieldName);
  }

  public static @Nonnull RestException ofExpiredCursor() {
    return new RestException(RestError.EXPIRED_CURSOR);
  }

  public @Nonnull String errorId() {
    return restError.errorId;
  }

  public @Nonnull List<Serializable> args() {
    return args;
  }

  public enum RestError {
    IMMUTABLE_FIELD("rest.bad_request.immutable_field"),

    MANDATORY_FIELD("rest.bad_request.mandatory_field"),

    EXPIRED_CURSOR("rest.bad_request.cursor_expired");

    private final String errorId;

    RestError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
