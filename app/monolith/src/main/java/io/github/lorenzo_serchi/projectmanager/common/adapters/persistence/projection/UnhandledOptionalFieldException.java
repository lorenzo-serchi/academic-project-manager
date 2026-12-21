/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection;

import jakarta.annotation.Nonnull;

/** An optional field was expected to have already been fetched/loaded by a previous stage. */
public class UnhandledOptionalFieldException extends RuntimeException {

  public UnhandledOptionalFieldException(@Nonnull Enum<?> field) {
    super("Optional field '" + field + "' should have already been handled.");
  }
}
