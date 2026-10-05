/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.security;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.PasswordStrengthEstimator;

@Alternative
@ApplicationScoped
public class TestPasswordStrengthEstimator implements PasswordStrengthEstimator {

  @Override
  public int measure(@Nonnull String password) {
    return 4;
  }
}
