/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model;

import jakarta.annotation.Nonnull;

/** Contract for entity ids. */
public interface EntityId {

  /**
   * Returns a string representation of the entity id.
   *
   * <p>Unlike {@link Object#toString()}, this ensures entity ids provide a conversion to string
   */
  @Nonnull
  String asString();
}
