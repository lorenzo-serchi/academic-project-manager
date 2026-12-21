/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util;

import jakarta.annotation.Nonnull;

public class EventDeserializationException extends RuntimeException {

  private EventDeserializationException(@Nonnull String message, @Nonnull Throwable cause) {
    super(message, cause);
  }

  public static @Nonnull EventDeserializationException ofInvalidFieldValue(
      @Nonnull String fieldIdentifier, @Nonnull String id, @Nonnull Throwable cause) {
    return new EventDeserializationException(
        "Unable to deserialize event '"
            + id
            + "'. The field '"
            + fieldIdentifier
            + "' has an invalid value.",
        cause);
  }
}
