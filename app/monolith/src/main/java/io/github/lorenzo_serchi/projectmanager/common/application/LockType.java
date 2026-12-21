/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application;

/** Enumerates the types of lock that may be obtained for an entity. */
public enum LockType {

  /** Optimistic lock. */
  OPTIMISTIC,

  /** Optimistic lock, with version update. */
  OPTIMISTIC_FORCE_INCREMENT,

  /** Pessimistic read lock. */
  PESSIMISTIC_READ,

  /** Pessimistic write lock. */
  PESSIMISTIC_WRITE,

  /** Pessimistic write lock, with version update. */
  PESSIMISTIC_FORCE_INCREMENT,

  /** No lock. */
  NONE
}
