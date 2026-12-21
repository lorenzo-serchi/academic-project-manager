/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.UserDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.HomogeneousPoissonTimeProcess;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.TimeDistribution;

@ApplicationScoped
public class UserGenerator {

  private static final Function<Integer, HomogeneousPoissonTimeProcess> USER_CREATION_PROCESS =
      count -> HomogeneousPoissonTimeProcess.of(count, AppModel.getDefaultUserCreationRange());

  private final UserDomainService userDomainService;

  @Inject
  UserGenerator(@Nonnull UserDomainService userDomainService) {
    this.userDomainService = userDomainService;
  }

  public @Nonnull User generateUser(@Nonnull UserModel userModel) {
    return doGenerateUser(userModel, AppModel.getDefaultUserCreationRange());
  }

  public @Nonnull User generateUser(
      @Nonnull UserModel userModel, @Nonnull TimeRange creationRange) {
    return doGenerateUser(userModel, creationRange);
  }

  public @Nonnull Set<User> generateUsersAverageCount(
      @Nonnull UserModel userModel, int averageCount) {
    return USER_CREATION_PROCESS
        .apply(averageCount)
        .mapInstants(createdAt -> generateUser(userModel, createdAt))
        .collect(Collectors.toSet());
  }

  public @Nonnull Set<User> generateUsers(
      @Nonnull UserModel userModel, @Nonnull TimeRange timeRange, int count) {
    return TimeDistribution.ofUniform(timeRange.getDuration())
        .sampleInstants(timeRange.start(), count)
        .map(createdAt -> generateUser(userModel, createdAt))
        .collect(Collectors.toSet());
  }

  private @Nonnull User doGenerateUser(
      @Nonnull UserModel userModel, @Nonnull TimeRange creationRange) {
    return generateUser(
        userModel,
        TimeDistribution.ofUniform(creationRange.getDuration())
            .sampleInstant(creationRange.start()));
  }

  private @Nonnull User generateUser(@Nonnull UserModel userModel, @Nonnull Instant createdAt) {
    final ModelGenerator<UserModel> modelGenerator = ModelGenerator.fromModel(userModel);
    final String firstName = modelGenerator.generateField(UserModel::firstName);
    final String lastName = modelGenerator.generateField(UserModel::lastName);
    return userDomainService.createUser(
        User.newBuilder()
            .userId(modelGenerator.generateField(UserModel::userId))
            .firstName(firstName)
            .lastName(lastName)
            .email(modelGenerator.generateField(m -> m.email(firstName, lastName)))
            .emailVerified(modelGenerator.generateField(UserModel::emailVerified))
            .username(
                modelGenerator.generateField(m ->
                    m.username() != null
                        ? m.username()
                        : m.usernameFromFullname(firstName, lastName)))
            .enabled(modelGenerator.generateField(UserModel::enabled))
            .roles(modelGenerator.generateField(UserModel::roles))
            .createdAt(createdAt));
  }
}
