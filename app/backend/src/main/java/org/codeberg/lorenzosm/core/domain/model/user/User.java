/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.user;

import static org.codeberg.lorenzosm.core.domain.model.user.UserProfile.emptyProfile;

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
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.core.domain.model.user.events.UserEvent;

// FIXME: split into separate read and write models.

/**
 * This entity includes both read-model related fields (which have a corresponding setter) and
 * write-model related fields.
 *
 * <p><Strong>Note</Strong>: firstName, lastName, email, and username are marked as @NotNull because
 * Keycloak is set up to guarantee it.
 */
@Entity
@Table(name = "users") // DB doesn't allow 'user' table
public class User extends AggregateRoot<UserId, UserEvent> {

  @Embedded
  @AttributeOverride(
      name = UserId_.ID,
      column = @Column(name = "user_id_ext", unique = true, nullable = false, updatable = false))
  private @NotNull UserId userId;

  private @NotNull String firstName;

  private @NotNull String lastName;

  private @NotNull String email;

  private boolean emailVerified;

  private @NotNull String username;

  // TODO: use this flag during all other business logic (?)
  private boolean enabled;

  @PastOrPresent
  private @NotNull Instant createdAt;

  @ElementCollection
  @Enumerated(EnumType.STRING)
  @Column(name = "role")
  private @NotNull Set<Role> roles;

  @Embedded
  private @NotNull UserProfile profile;

  protected User() {}

  public User(
      @Nonnull UserId userId,
      @Nonnull String firstName,
      @Nonnull String lastName,
      @Nonnull String email,
      boolean emailVerified,
      @Nonnull String username,
      boolean enabled,
      @Nonnull Set<Role> roles,
      @Nonnull Instant createdAt) {
    this.userId = Objects.requireNonNull(userId);
    this.firstName = Objects.requireNonNull(firstName);
    this.lastName = Objects.requireNonNull(lastName);
    this.email = Objects.requireNonNull(email);
    this.emailVerified = emailVerified;
    this.username = Objects.requireNonNull(username);
    this.enabled = enabled;
    this.roles = new HashSet<>(roles);
    this.createdAt = Objects.requireNonNull(createdAt);
    this.profile = emptyProfile();
  }

  public void changeSummary(@Nullable UserSummary userSummary) {
    profile.changeSummary(userSummary);
  }

  public void changeAbout(@Nullable UserAbout userAbout) {
    profile.changeAbout(userAbout);
  }

  public void changeProfilePicture(@Nullable Picture profilePicture) {
    profile.changeProfilePicture(profilePicture);
  }

  public void changeContactPhone(@Nullable Phone contactPhone) {
    profile.changeContactPhone(contactPhone);
  }

  public void changeContactEmail(@Nullable Email email) {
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

  public @Nonnull UserId getUserId() {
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

  public @Nonnull Set<Role> getRoles() {
    return roles;
  }

  public void setRoles(@Nonnull Set<Role> roles) {
    this.roles = roles;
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
  public int hashCode() {
    return Objects.hash(super.hashCode(), userId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", User.class.getSimpleName() + "[", "]")
        .add("userId=" + userId)
        .toString();
  }
}
