/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model;

/**
 * Used to signal whether entities marked as deleted are to be included in queries made to
 * repositories.
 */
public enum Tombstoned {
  /** Include tombstoned entities in queries. */
  INCLUDE,

  /** Exclude tombstoned entities in queries. */
  EXCLUDE,

  /** Only include tombstoned entities in queries. */
  ONLY
}
