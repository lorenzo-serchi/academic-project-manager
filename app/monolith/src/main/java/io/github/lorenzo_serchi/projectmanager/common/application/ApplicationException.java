/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application;

import jakarta.annotation.Nonnull;
import java.io.Serial;

public class ApplicationException extends RuntimeException {

  @Serial private static final long serialVersionUID = -7046102155894972046L;
  private final ApplicationError applicationError;

  private ApplicationException(
      @Nonnull ApplicationError applicationError, @Nonnull String message) {
    super(message);
    this.applicationError = applicationError;
  }

  private ApplicationException(
      @Nonnull ApplicationError applicationError, @Nonnull Throwable cause) {
    super(cause);
    this.applicationError = applicationError;
  }

  private ApplicationException(
      @Nonnull ApplicationError applicationError,
      @Nonnull String message,
      @Nonnull Throwable cause) {
    super(message, cause);
    this.applicationError = applicationError;
  }

  public static @Nonnull ApplicationException ofMismatchedRequestReviewType() {
    return new ApplicationException(
        ApplicationError.MISMATCHED_REQUEST_REVIEW_TYPE,
        ApplicationError.MISMATCHED_REQUEST_REVIEW_TYPE.internalMessage);
  }

  public static @Nonnull ApplicationException ofConcurrency(@Nonnull Throwable cause) {
    return new ApplicationException(
        ApplicationError.CONCURRENCY, ApplicationError.CONCURRENCY.internalMessage(), cause);
  }

  public static @Nonnull ApplicationException ofConflict(@Nonnull Throwable cause) {
    return new ApplicationException(
        ApplicationError.CONFLICT, ApplicationError.CONFLICT.internalMessage(), cause);
  }

  public static @Nonnull ApplicationException ofPersistence(@Nonnull Throwable cause) {
    return new ApplicationException(
        ApplicationError.PERSISTENCE, ApplicationError.PERSISTENCE.internalMessage(), cause);
  }

  public static @Nonnull ApplicationException ofDataCorruption(@Nonnull String message) {
    return new ApplicationException(ApplicationError.DATA_CORRUPTION, message);
  }

  public static @Nonnull ApplicationException ofGeneric(@Nonnull Throwable cause) {
    return new ApplicationException(ApplicationError.GENERIC, cause);
  }

  public @Nonnull ApplicationError appError() {
    return applicationError;
  }

  /** Error that may occur at the application layer. */
  public enum ApplicationError {
    /**
     * There was an attempt to review a request of a type with a command for a different type of
     * request.
     */
    MISMATCHED_REQUEST_REVIEW_TYPE(
        "request.mismatched_request_review_type",
        "Attempted to review a request with an incompatible review command"),

    /** There was an attempt to modify the same resource within competing transactions. */
    CONCURRENCY("application.concurrency.error", "Concurrency error occurred."),

    /** There was an attempt to create a resource that violates some unique constraint. */
    CONFLICT("application.conflict.error", "Conflict error occurred."),

    /** A problem occurred when attempting to persist data. */
    PERSISTENCE("application.persistence.error", "Persistence error occurred."),

    /** A data corruption error was detected. */
    DATA_CORRUPTION("application.data_corruption.error", "Data corruption error occurred."),

    /** Catch-all type for generic application errors. */
    GENERIC("application.generic.error", "Generic error occurred.");

    private final String errorId;
    private final String internalMessage;

    ApplicationError(@Nonnull String errorId, @Nonnull String internalMessage) {
      this.errorId = errorId;
      this.internalMessage = internalMessage;
    }

    public @Nonnull String errorId() {
      return errorId;
    }

    public @Nonnull String internalMessage() {
      return internalMessage;
    }
  }
}
