/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.security;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.PasswordException;
import org.codeberg.lorenzosm.core.domain.services.PasswordHashingService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Dependent
public class BcryptPasswordHashingService implements PasswordHashingService {

  private static final int BCRYPT_STRENGTH = 10; // Tune depending on hardware
  private static final int MAX_LENGTH = 72; // BCrypt usable bytes
  private static final BCryptPasswordEncoder passwordEncoder =
      new BCryptPasswordEncoder(BCryptPasswordEncoder.BCryptVersion.$2B, BCRYPT_STRENGTH);

  @Override
  public String hash(@Nonnull String password) {
    if (password.length() > MAX_LENGTH) {
      throw PasswordException.ofTooLong(MAX_LENGTH);
    }
    return passwordEncoder.encode(password);
  }

  @Override
  public boolean verify(@Nonnull String inputPassword, @Nonnull String passwordHash) {
    return passwordEncoder.matches(inputPassword, passwordHash);
  }
}
