/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model.exceptions;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.EntityExistsError;

public class EntityExistsException extends RuntimeException {

  @Serial private static final long serialVersionUID = 2833043319252550181L;
  private final EntityExistsError error;
  private final List<Serializable> args;

  private EntityExistsException() {
    this.error = null;
    this.args = new ArrayList<>();
  }

  protected EntityExistsException(@Nonnull EntityExistsError error, Serializable... args) {
    this.error = error;
    this.args = List.of(args);
  }

  public static @Nonnull EntityExistsException ofGeneric() {
    return new EntityExistsException();
  }

  public @Nullable EntityExistsError error() {
    return error;
  }

  public @Nonnull Object[] args() {
    return args.toArray();
  }
}
