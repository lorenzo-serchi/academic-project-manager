/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.util.security;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.PasswordStrengthEstimator;

@ApplicationScoped
@Alternative
@Priority(1)
public class DummyPasswordStrengthEstimator implements PasswordStrengthEstimator {

  @Override
  public int measure(@Nonnull String password) {
    return 4;
  }
}
