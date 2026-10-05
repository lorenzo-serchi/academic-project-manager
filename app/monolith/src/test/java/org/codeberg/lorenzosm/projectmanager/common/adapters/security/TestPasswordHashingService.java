/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.security;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.PasswordHashingService;

@Alternative
@ApplicationScoped
public class TestPasswordHashingService implements PasswordHashingService {

  @Override
  public String hash(@Nonnull String plainPassword) {
    return plainPassword;
  }

  @Override
  public boolean verify(@Nonnull String plainPassword, @Nonnull String storedHash) {
    return true;
  }
}
