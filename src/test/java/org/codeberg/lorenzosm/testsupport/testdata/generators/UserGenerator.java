/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.instancio.Instancio;
import org.instancio.Model;

public final class UserGenerator {

  private UserGenerator() {}

  public static @Nonnull User generateUser(@Nonnull Model<User> userModel) {
    return Instancio.of(userModel).create();
  }

  public static @Nonnull Set<User> generateUsers(@Nonnull Model<User> userModel, int userCount) {
    return Instancio.ofSet(userModel).size(userCount).create();
  }
}
