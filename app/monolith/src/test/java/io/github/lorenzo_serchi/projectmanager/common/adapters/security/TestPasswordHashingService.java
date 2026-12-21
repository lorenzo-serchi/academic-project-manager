/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.security;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.PasswordHashingService;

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
