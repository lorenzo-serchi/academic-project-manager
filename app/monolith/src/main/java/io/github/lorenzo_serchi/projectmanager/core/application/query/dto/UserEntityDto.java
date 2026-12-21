/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Email;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Phone;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Picture;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSummary;

public record UserEntityDto(
    // non-optional fields
    long id,
    @Nonnull UserIdExt userId,
    @Nonnull String firstName,
    @Nonnull String lastName,
    @Nonnull String username,
    @Nonnull Instant createdAt,
    // optional fields
    @Nullable Set<UserRole> roles,
    @Nullable String email,
    @Nullable Boolean emailVerified,
    @Nullable Email contactEmail,
    @Nullable Phone contactPhone,
    @Nullable UserAbout about,
    @Nullable UserSummary summary,
    @Nullable Picture profilePicture)
    implements EntityDto {

  private UserEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.userId,
        builder.firstName,
        builder.lastName,
        builder.username,
        builder.createdAt,
        builder.roles,
        builder.email,
        builder.emailVerified,
        builder.contactEmail,
        builder.contactPhone,
        builder.about,
        builder.summary,
        builder.profilePicture);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private UserIdExt userId;
    private String firstName;
    private String lastName;
    private String username;
    private Instant createdAt;
    private Set<UserRole> roles;
    private String email;
    private Boolean emailVerified;
    private Email contactEmail;
    private Phone contactPhone;
    private UserAbout about;
    private UserSummary summary;
    private Picture profilePicture;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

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

    public Builder username(@Nonnull String username) {
      this.username = username;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder roles(@Nullable Set<UserRole> roles) {
      this.roles = roles;
      return this;
    }

    public Builder email(@Nullable String email) {
      this.email = email;
      return this;
    }

    public Builder emailVerified(@Nullable Boolean emailVerified) {
      this.emailVerified = emailVerified;
      return this;
    }

    public Builder contactEmail(@Nullable Email contactEmail) {
      this.contactEmail = contactEmail;
      return this;
    }

    public Builder contactPhone(@Nullable Phone contactPhone) {
      this.contactPhone = contactPhone;
      return this;
    }

    public Builder about(@Nullable UserAbout about) {
      this.about = about;
      return this;
    }

    public Builder summary(@Nullable UserSummary summary) {
      this.summary = summary;
      return this;
    }

    public Builder profilePicture(@Nullable Picture profilePicture) {
      this.profilePicture = profilePicture;
      return this;
    }

    public UserEntityDto build() {
      return new UserEntityDto(this);
    }
  }
}
