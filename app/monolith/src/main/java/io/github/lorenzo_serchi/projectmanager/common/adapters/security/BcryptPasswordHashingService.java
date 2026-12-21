/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.security;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import java.security.SecureRandom;
import org.bouncycastle.crypto.generators.OpenBSDBCrypt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.PasswordException;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.PasswordHashingService;

@ApplicationScoped
public class BcryptPasswordHashingService implements PasswordHashingService {

  // FIXME [production] increase BCrypt cost factor for better security
  private static final int BCRYPT_COST_FACTOR = 12; // Tune depending on hardware
  private static final int MAX_LENGTH = 72; // BCrypt usable bytes
  private static final int BCRYPT_SALT_LENGTH = 16;
  private static final SecureRandom RANDOM = new SecureRandom();

  @Override
  public String hash(@Nonnull String plainPassword) {
    if (plainPassword.length() > MAX_LENGTH) {
      throw PasswordException.ofTooLong(MAX_LENGTH);
    }
    final byte[] salt = new byte[BCRYPT_SALT_LENGTH];
    RANDOM.nextBytes(salt);
    return OpenBSDBCrypt.generate(plainPassword.toCharArray(), salt, BCRYPT_COST_FACTOR);
  }

  @Override
  public boolean verify(@Nonnull String plainPassword, @Nonnull String storedHash) {
    return OpenBSDBCrypt.checkPassword(storedHash, plainPassword.toCharArray());
  }
}
