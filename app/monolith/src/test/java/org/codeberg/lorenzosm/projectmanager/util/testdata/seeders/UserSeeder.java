/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.UserGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.UserModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
@Transactional(TxType.REQUIRES_NEW)
public class UserSeeder {

  private final UserGenerator userGenerator;

  @Inject
  UserSeeder(@Nonnull UserGenerator userGenerator) {
    this.userGenerator = userGenerator;
  }

  public @Nonnull Set<User> createUsers(int count) {
    return userGenerator.generateUsers(UserModel.ofDefault(), count);
  }

  public @Nonnull User createUser(@Nonnull UserModel userModel) {
    return userGenerator.generateUser(userModel);
  }

  public @Nonnull User createUser() {
    return userGenerator.generateUser(UserModel.ofDefault());
  }

  public @Nonnull User createUser(@Nonnull UserModel userModel, @Nonnull TimeRange creationRange) {
    return userGenerator.generateUser(userModel, creationRange);
  }

  public @Nonnull User createProfessor() {
    return userGenerator.generateUser(UserModel.ofProfessor());
  }

  public @Nonnull User createStudent() {
    return userGenerator.generateUser(UserModel.ofStudent());
  }
}
