/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model.exceptions;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public abstract class EntityNotFoundException extends RuntimeException {

  private final String messageKey;
  private final String entityId;

  protected EntityNotFoundException(@Nonnull String messageKey, @Nonnull String entityId) {
    this.messageKey = messageKey;
    this.entityId = entityId;
  }

  protected EntityNotFoundException(@Nonnull String messageKey) {
    this.messageKey = messageKey;
    this.entityId = null;
  }

  public @Nonnull String messageKey() {
    return messageKey;
  }

  public @Nullable String entityId() {
    return entityId;
  }
}
