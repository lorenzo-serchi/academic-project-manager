/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.security;

import com.nulabinc.zxcvbn.Zxcvbn;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.core.domain.services.PasswordStrengthEstimator;

@Dependent
public class ZxcvbnPasswordStrengthEstimator implements PasswordStrengthEstimator {

  private static final Zxcvbn zxcvbn = new Zxcvbn();

  @Override
  public int measure(@Nonnull String password) {
    return zxcvbn.measure(password).getScore();
  }
}
