/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.events.UserEvent;

/**
 * This entity includes both read-model related fields (which have a corresponding setter) and
 * write-model related fields.
 *
 * <p><Strong>Note</Strong>: firstName, lastName, email, and username are marked as @NotNull because
 * Keycloak is set up to guarantee it.
 */
@Entity
@Table(name = "users") // DB doesn't allow 'user' table
public class User extends AggregateRoot<UserIdExt, UserEvent> {

  // Domain Assertions
  public static final DomainAssertion<User> summaryChange =
      (user, runner) -> {
        if (!user.enabled) {
          runner.addException(UserException::ofCannotChangeDisabledUser);
        }
      };

  public static final DomainAssertion<User> aboutChange =
      (user, runner) -> {
        if (!user.enabled) {
          runner.addException(UserException::ofCannotChangeDisabledUser);
        }
      };

  public static final DomainAssertion<User> profilePictureChange =
      (user, runner) -> {
        if (!user.enabled) {
          runner.addException(UserException::ofCannotChangeDisabledUser);
        }
      };

  public static final DomainAssertion<User> contactPhoneChange =
      (user, runner) -> {
        if (!user.enabled) {
          runner.addException(UserException::ofCannotChangeDisabledUser);
        }
      };

  public static final DomainAssertion<User> contactEmailChange =
      (user, runner) -> {
        if (!user.enabled) {
          runner.addException(UserException::ofCannotChangeDisabledUser);
        }
      };

  @Embedded
  @AttributeOverride(
      name = UserIdExt_.ID,
      column = @Column(name = "user_id_ext", unique = true, nullable = false, updatable = false))
  private @NotNull UserIdExt userId;

  private @NotNull String firstName;

  private @NotNull String lastName;

  private @NotNull String email;

  private boolean emailVerified;

  private @NotNull String username;

  private boolean enabled;

  @PastOrPresent private @NotNull Instant createdAt;

  @ElementCollection
  @Enumerated(EnumType.STRING)
  @Column(name = "role")
  private @NotNull Set<UserRole> roles;

  @Embedded private @NotNull UserProfile profile;

  protected User() {}

  private User(@Nonnull Builder builder) {
    userId = Objects.requireNonNull(builder.userId);
    firstName = Objects.requireNonNull(builder.firstName);
    lastName = Objects.requireNonNull(builder.lastName);
    email = Objects.requireNonNull(builder.email);
    emailVerified = Objects.requireNonNull(builder.emailVerified);
    username = Objects.requireNonNull(builder.username);
    enabled = Objects.requireNonNull(builder.enabled);
    createdAt = Objects.requireNonNull(builder.createdAt);
    roles = Set.copyOf(builder.roles);
    profile = UserProfile.emptyProfile();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public void changeSummary(@Nullable UserSummary userSummary) {
    summaryChange.assertFor(this);
    profile.changeSummary(userSummary);
  }

  public void changeAbout(@Nullable UserAbout userAbout) {
    aboutChange.assertFor(this);
    profile.changeAbout(userAbout);
  }

  public void changeProfilePicture(@Nullable Picture profilePicture) {
    profilePictureChange.assertFor(this);
    profile.changeProfilePicture(profilePicture);
  }

  public void changeContactPhone(@Nullable Phone contactPhone) {
    contactPhoneChange.assertFor(this);
    profile.changeContactPhone(contactPhone);
  }

  public void changeContactEmail(@Nullable Email email) {
    contactEmailChange.assertFor(this);
    profile.changeContactEmail(email);
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public boolean isEmailVerified() {
    return emailVerified;
  }

  public void setEmailVerified(boolean emailVerified) {
    this.emailVerified = emailVerified;
  }

  public @Nonnull String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public @Nonnull String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public @Nonnull UserIdExt getUserId() {
    return userId;
  }

  public @Nonnull String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public @Nonnull String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public @Nullable UserSummary getSummary() {
    return profile.getSummary();
  }

  public @Nullable UserAbout getAbout() {
    return profile.getAbout();
  }

  public @Nullable Picture getProfilePicture() {
    return profile.getProfilePicture();
  }

  public @Nullable Phone getContactPhone() {
    return profile.getContactPhone();
  }

  public @Nullable Email getContactEmail() {
    return profile.getContactEmail();
  }

  public @Nonnull Set<UserRole> getRoles() {
    return roles;
  }

  public void setRoles(@Nonnull Set<UserRole> roles) {
    this.roles = roles;
  }

  /** <strong>Performance note</strong>: {@code roles} is expected to be loaded. */
  public boolean isProfessor() {
    return roles.contains(UserRole.PROFESSOR);
  }

  /** <strong>Performance note</strong>: {@code roles} is expected to be loaded. */
  public boolean isStudent() {
    return roles.contains(UserRole.STUDENT);
  }

  /** <strong>Performance note</strong>: {@code roles} is expected to be loaded. */
  public boolean isAdmin() {
    return roles.contains(UserRole.ADMIN);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), userId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof User user)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(userId, user.userId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", User.class.getSimpleName() + "[", "]")
        .add("userId=" + userId)
        .toString();
  }

  public enum UserLoadableField implements EntityLoadableField {
    ROLES
  }

  public static final class Builder {

    private UserIdExt userId;
    private String firstName;
    private String lastName;
    private String email;
    private Boolean emailVerified;
    private String username;
    private Boolean enabled;
    private Instant createdAt;
    private Set<UserRole> roles;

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

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder roles(@Nonnull Set<UserRole> roles) {
      this.roles = roles;
      return this;
    }

    public @Nonnull User build() {
      return new User(this);
    }
  }
}
