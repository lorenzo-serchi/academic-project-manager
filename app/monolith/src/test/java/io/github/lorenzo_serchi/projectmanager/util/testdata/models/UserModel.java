/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.util.Pair;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRole;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.CategoricalDistribution;

public final class UserModel {

  // parameters
  private static final double ADMIN_ROLE_PROBABILITY = 0.01;
  private static final double PROFESSOR_ROLE_PROBABILITY = 0.09;
  private static final double STUDENT_ROLE_PROBABILITY = 0.90;
  private static final double EMAIL_VERIFIED_PROBABILITY = 0.99;
  private static final double ENABLED_PROBABILITY = 0.95;

  // distributions
  private static final CategoricalDistribution<UserRole> ROLE_DISTRIBUTION =
      CategoricalDistribution.of(
          Arrays.stream(UserRole.values())
              .map(
                  userRole ->
                      new Pair<>(
                          userRole,
                          switch (userRole) {
                            case ADMIN -> ADMIN_ROLE_PROBABILITY;
                            case PROFESSOR -> PROFESSOR_ROLE_PROBABILITY;
                            case STUDENT -> STUDENT_ROLE_PROBABILITY;
                          }))
              .toList());

  // defaults
  private static final FieldGenerator<Set<UserRole>> DEFAULT_ROLES =
      ctx -> Set.of(ROLE_DISTRIBUTION.sample());
  private static final FieldGenerator<UserIdExt> DEFAULT_USER_ID =
      ctx -> UserIdExt.of(ctx.faker().internet().uuid());
  private static final FieldGenerator<String> DEFAULT_FIRST_NAME =
      ctx -> ctx.faker().name().firstName();
  private static final FieldGenerator<String> DEFAULT_LAST_NAME =
      ctx -> ctx.faker().name().lastName();
  private static final FieldGenerator<Boolean> DEFAULT_EMAIL_VERIFIED =
      ctx -> ctx.sampleBernoulli(EMAIL_VERIFIED_PROBABILITY);
  private static final FieldGenerator<Boolean> DEFAULT_ENABLED =
      ctx -> ctx.sampleBernoulli(ENABLED_PROBABILITY);

  private final FieldGenerator<UserIdExt> userId;
  private final FieldGenerator<String> firstName;
  private final FieldGenerator<String> lastName;
  private final FieldGenerator<Boolean> emailVerified;
  private final FieldGenerator<Boolean> enabled;
  private final FieldGenerator<Set<UserRole>> roles;
  private final FieldGenerator<String> username;

  private UserModel(@Nonnull Builder builder) {
    userId = Objects.requireNonNull(builder.userId);
    firstName = Objects.requireNonNull(builder.firstName);
    lastName = Objects.requireNonNull(builder.lastName);
    emailVerified = Objects.requireNonNull(builder.emailVerified);
    enabled = Objects.requireNonNull(builder.enabled);
    roles = Objects.requireNonNull(builder.roles);
    username = builder.username;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static @Nonnull UserModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull UserModel ofAdmin() {
    return newAdminBuilder().build();
  }

  public static @Nonnull UserModel ofProfessor() {
    return newProfessorBuilder().build();
  }

  public static @Nonnull UserModel ofVerifiedProfessor() {
    return newProfessorBuilder().emailVerified(true).build();
  }

  public static @Nonnull UserModel ofStudent() {
    return newStudentBuilder().build();
  }

  public static @Nonnull UserModel ofVerifiedStudent() {
    return newStudentBuilder().emailVerified(true).build();
  }

  public static @Nonnull UserModel ofUnVerifiedStudent() {
    return newStudentBuilder().emailVerified(false).build();
  }

  public static @Nonnull Builder newAdminBuilder() {
    return newBuilder().roles(ctx -> Set.of(UserRole.ADMIN));
  }

  public static @Nonnull Builder newProfessorBuilder() {
    return newBuilder().roles(ctx -> Set.of(UserRole.PROFESSOR));
  }

  public static @Nonnull Builder newStudentBuilder() {
    return newBuilder().roles(ctx -> Set.of(UserRole.STUDENT));
  }

  public @Nonnull FieldGenerator<UserIdExt> userId() {
    return userId;
  }

  public @Nonnull FieldGenerator<String> firstName() {
    return firstName;
  }

  public @Nonnull FieldGenerator<String> lastName() {
    return lastName;
  }

  public @Nonnull FieldGenerator<String> email(
      @Nonnull String firstName, @Nonnull String lastName) {
    return ctx -> ctx.faker().internet().emailAddress(firstName + " " + lastName);
  }

  public @Nonnull FieldGenerator<String> usernameFromFullname(
      @Nonnull String firstName, @Nonnull String lastName) {
    return ctx ->
        firstName.toLowerCase()
            + "."
            + lastName.toLowerCase()
            + ctx.faker().number().randomNumber(3);
  }

  public @Nullable FieldGenerator<String> username() {
    return username;
  }

  public @Nonnull FieldGenerator<Boolean> emailVerified() {
    return emailVerified;
  }

  public @Nonnull FieldGenerator<Boolean> enabled() {
    return enabled;
  }

  public @Nonnull FieldGenerator<Set<UserRole>> roles() {
    return roles;
  }

  public static final class Builder {

    private FieldGenerator<UserIdExt> userId = DEFAULT_USER_ID;
    private FieldGenerator<String> firstName = DEFAULT_FIRST_NAME;
    private FieldGenerator<String> lastName = DEFAULT_LAST_NAME;
    private FieldGenerator<Boolean> emailVerified = DEFAULT_EMAIL_VERIFIED;
    private FieldGenerator<Boolean> enabled = DEFAULT_ENABLED;
    private FieldGenerator<Set<UserRole>> roles = DEFAULT_ROLES;
    private FieldGenerator<String> username;

    private Builder() {}

    public Builder userId(@Nonnull FieldGenerator<UserIdExt> userId) {
      this.userId = userId;
      return this;
    }

    public Builder firstName(@Nonnull FieldGenerator<String> firstName) {
      this.firstName = firstName;
      return this;
    }

    public Builder lastName(@Nonnull FieldGenerator<String> lastName) {
      this.lastName = lastName;
      return this;
    }

    public Builder emailVerified(@Nonnull FieldGenerator<Boolean> emailVerified) {
      this.emailVerified = emailVerified;
      return this;
    }

    public Builder emailVerified(boolean emailVerified) {
      this.emailVerified = ctx -> emailVerified;
      return this;
    }

    public Builder enabled(@Nonnull FieldGenerator<Boolean> enabled) {
      this.enabled = enabled;
      return this;
    }

    public Builder roles(@Nonnull FieldGenerator<Set<UserRole>> roles) {
      this.roles = roles;
      return this;
    }

    public Builder username(@Nonnull FieldGenerator<String> username) {
      this.username = username;
      return this;
    }

    public @Nonnull UserModel build() {
      return new UserModel(this);
    }
  }
}
