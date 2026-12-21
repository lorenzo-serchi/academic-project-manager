/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.security;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.PasswordStrengthEstimator;

@Alternative
@ApplicationScoped
public class TestPasswordStrengthEstimator implements PasswordStrengthEstimator {

  @Override
  public int measure(@Nonnull String password) {
    return 4;
  }
}
