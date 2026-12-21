/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;

// FIXME [clean-architecture] this is a Security/AuthZ concern. It does not belong in the Domain.
public interface PasswordStrengthEstimator {

  /**
   * Provides a measure of the strength of a password on a scale from 0-4. Each value is associated
   * with an estimate of the number of attempts needed to guess the password:
   *
   * <ol start="0">
   *   <li>too guessable: risky password. (guesses < 10^3)
   *   <li>very guessable: protection from throttled online attacks. (guesses < 10^6)
   *   <li>somewhat guessable: protection from unthrottled online attacks. (guesses < 10^8)
   *   <li>safely unguessable: moderate protection from offline slow-hash scenario. (guesses <
   *       10^10)
   *   <li>very unguessable: strong protection from offline slow-hash scenario. (guesses >= 10^10)
   * </ol>
   *
   * @param password to measure the strength of.
   */
  int measure(@Nonnull String password);
}
