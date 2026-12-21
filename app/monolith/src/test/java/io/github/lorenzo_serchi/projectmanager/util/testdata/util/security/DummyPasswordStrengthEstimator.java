/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.util.security;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.PasswordStrengthEstimator;

@ApplicationScoped
@Alternative
@Priority(1)
public class DummyPasswordStrengthEstimator implements PasswordStrengthEstimator {

  @Override
  public int measure(@Nonnull String password) {
    return 4;
  }
}
