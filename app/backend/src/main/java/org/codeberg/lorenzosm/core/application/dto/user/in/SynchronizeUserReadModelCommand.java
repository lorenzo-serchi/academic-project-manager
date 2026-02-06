/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.user.Role;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public class SynchronizeUserReadModelCommand {

  private final UserId userId;
  private final String firstName;
  private final String lastName;
  private final String email;
  private final boolean emailVerified;
  private final String username;
  private final boolean enabled;
  private final Set<Role> roles;
  private final Instant createdAt;

  private SynchronizeUserReadModelCommand(Builder builder) {
    userId = builder.userId;
    firstName = builder.firstName;
    lastName = builder.lastName;
    email = builder.email;
    emailVerified = builder.emailVerified;
    username = builder.username;
    enabled = builder.enabled;
    roles = builder.roles;
    createdAt = builder.createdAt;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull UserId userId() {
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

  public @Nonnull Set<Role> roles() {
    return roles;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public static final class Builder {

    private UserId userId;
    private String firstName;
    private String lastName;
    private String email;
    private boolean emailVerified;
    private String username;
    private boolean enabled;
    private Set<Role> roles;
    private Instant createdAt;

    private Builder() {
    }

    public Builder userId(@Nonnull UserId userId) {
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

    public Builder roles(@Nonnull Set<Role> roles) {
      this.roles = roles;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public SynchronizeUserReadModelCommand build() {
      return new SynchronizeUserReadModelCommand(this);
    }
  }
}
