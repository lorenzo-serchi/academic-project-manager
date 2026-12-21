/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.UserGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
@Transactional
public class UserSeeder {

  private final UserGenerator userGenerator;

  @Inject
  UserSeeder(@Nonnull UserGenerator userGenerator) {
    this.userGenerator = userGenerator;
  }

  public @Nonnull Set<User> createUsers(int count) {
    return userGenerator.generateUsers(
        UserModel.ofDefault(), AppModel.getDefaultUserCreationRange(), count);
  }

  public @Nonnull Set<User> createUsers(@Nonnull UserModel userModel, int count) {
    return userGenerator.generateUsers(userModel, AppModel.getDefaultUserCreationRange(), count);
  }

  public @Nonnull Set<User> createUsers(
      @Nonnull UserModel userModel, @Nonnull TimeRange timeRange, int count) {
    return userGenerator.generateUsers(userModel, timeRange, count);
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
