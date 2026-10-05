/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.security;

import com.nulabinc.zxcvbn.Zxcvbn;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.PasswordStrengthEstimator;

@ApplicationScoped
public class ZxcvbnPasswordStrengthEstimator implements PasswordStrengthEstimator {

  private static final Zxcvbn zxcvbn = new Zxcvbn();

  @Override
  public int measure(@Nonnull String password) {
    return zxcvbn.measure(password).getScore();
  }
}
