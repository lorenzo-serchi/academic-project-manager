/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.models;

import static org.instancio.Select.all;
import static org.instancio.Select.field;

import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.user.Role;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.user.UserGenerator;
import org.instancio.Instancio;
import org.instancio.Model;

public final class UserModels {

  /**
   * A randomly generated user with randomly selected roles.
   *
   * <p>
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see org.codeberg.lorenzosm.testsupport.testdata.generators.UserGenerator
   */
  public static final Model<User> USER_MODEL = Instancio.of(User.class)
      .supply(all(User.class), new UserGenerator())
      .toModel();

  /**
   * A randomly generated user with the professor role.
   *
   * <p>
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see org.codeberg.lorenzosm.testsupport.testdata.generators.UserGenerator
   */
  public static final Model<User> PROFESSOR_MODEL = Instancio.of(USER_MODEL)
      .supply(field(User::getRoles), () -> Set.of(Role.PROFESSOR)).toModel();

  /**
   * A randomly generated user with the admin role.
   *
   * <p>
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see org.codeberg.lorenzosm.testsupport.testdata.generators.UserGenerator
   */
  public static final Model<User> ADMIN_MODEL = Instancio.of(USER_MODEL)
      .supply(field(User::getRoles), () -> Set.of(Role.ADMIN)).toModel();

  /**
   * A randomly generated user with the student role.
   *
   * <p>
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see org.codeberg.lorenzosm.testsupport.testdata.generators.UserGenerator
   */
  public static final Model<User> STUDENT_MODEL = Instancio.of(USER_MODEL)
      .supply(field(User::getRoles), () -> Set.of(Role.STUDENT)).toModel();

  private UserModels() {}
}
