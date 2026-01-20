/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityExistsException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.EntityExistsError;

// FIXME: [Clean Architecture] put in ResourceException. This exists solely to aid the Rest layer
// (maps to 409).
public class ResourceExistsException extends EntityExistsException {

  private ResourceExistsException(
      @Nonnull ResourceExistsError resourceExistsError, Serializable... args) {
    super(resourceExistsError, args);
  }

  public static @Nonnull ResourceExistsException ofGeneric() {
    return new ResourceExistsException(ResourceExistsError.GENERIC);
  }

  public enum ResourceExistsError implements EntityExistsError {
    GENERIC("resource.exists");

    private final String errorId;

    ResourceExistsError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
