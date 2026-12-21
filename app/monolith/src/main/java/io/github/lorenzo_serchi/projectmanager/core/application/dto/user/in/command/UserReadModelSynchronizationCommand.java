/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.command;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRole;

public class UserReadModelSynchronizationCommand {

  private final UserIdExt userId;
  private final String firstName;
  private final String lastName;
  private final String email;
  private final boolean emailVerified;
  private final String username;
  private final boolean enabled;
  private final Set<UserRole> userRoles;
  private final Instant createdAt;

  private UserReadModelSynchronizationCommand(@Nonnull Builder builder) {
    userId = builder.userId;
    firstName = builder.firstName;
    lastName = builder.lastName;
    email = builder.email;
    emailVerified = builder.emailVerified;
    username = builder.username;
    enabled = builder.enabled;
    userRoles = builder.userRoles;
    createdAt = builder.createdAt;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull UserIdExt userId() {
    return userId;
  }

  public @Nonnull String firstName() {
    return firstName;
  }

  public @Nonnull String lastName() {
    return lastName;
  }

  public @Nonnull String email() {
    return email;
  }

  public @Nonnull String username() {
    return username;
  }

  public boolean emailVerified() {
    return emailVerified;
  }

  public boolean enabled() {
    return enabled;
  }

  public @Nonnull Set<UserRole> roles() {
    return userRoles;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public static final class Builder {

    private UserIdExt userId;
    private String firstName;
    private String lastName;
    private String email;
    private boolean emailVerified;
    private String username;
    private boolean enabled;
    private Set<UserRole> userRoles;
    private Instant createdAt;

    private Builder() {}

    public Builder userId(@Nonnull UserIdExt userId) {
      this.userId = userId;
      return this;
    }

    public Builder firstName(@Nonnull String firstName) {
      this.firstName = firstName;
      return this;
    }

    public Builder lastName(@Nonnull String lastName) {
      this.lastName = lastName;
      return this;
    }

    public Builder email(@Nonnull String email) {
      this.email = email;
      return this;
    }

    public Builder emailVerified(boolean emailVerified) {
      this.emailVerified = emailVerified;
      return this;
    }

    public Builder username(@Nonnull String username) {
      this.username = username;
      return this;
    }

    public Builder enabled(boolean enabled) {
      this.enabled = enabled;
      return this;
    }

    public Builder roles(@Nonnull Set<UserRole> userRoles) {
      this.userRoles = userRoles;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public UserReadModelSynchronizationCommand build() {
      return new UserReadModelSynchronizationCommand(this);
    }
  }
}
