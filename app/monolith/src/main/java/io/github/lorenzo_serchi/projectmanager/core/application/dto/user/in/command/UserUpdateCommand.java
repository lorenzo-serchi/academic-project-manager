/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Email;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Phone;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Picture;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSummary;

public class UserUpdateCommand {

  private final UserIdExt userId;
  private final NullableUpdate<Email> contactEmail;
  private final NullableUpdate<Phone> contactPhone;
  private final NullableUpdate<UserAbout> userAbout;
  private final NullableUpdate<UserSummary> userSummary;
  private final NullableUpdate<Picture> profilePicture;

  private UserUpdateCommand(@Nonnull Builder builder) {
    userId = Objects.requireNonNull(builder.userId);
    contactEmail = builder.contactEmail;
    contactPhone = builder.contactPhone;
    userAbout = builder.userAbout;
    userSummary = builder.userSummary;
    profilePicture = builder.profilePicture;
  }

  public static Builder newBuilder(UserIdExt userId) {
    return new Builder(userId);
  }

  public @Nonnull UserIdExt userId() {
    return userId;
  }

  public @Nullable NullableUpdate<Email> contactEmail() {
    return contactEmail;
  }

  public @Nullable NullableUpdate<Phone> contactPhone() {
    return contactPhone;
  }

  public @Nullable NullableUpdate<UserAbout> about() {
    return userAbout;
  }

  public @Nullable NullableUpdate<UserSummary> summary() {
    return userSummary;
  }

  public @Nullable NullableUpdate<Picture> profilePicture() {
    return profilePicture;
  }

  public static final class Builder {

    private UserIdExt userId;
    private NullableUpdate<Email> contactEmail;
    private NullableUpdate<Phone> contactPhone;
    private NullableUpdate<UserAbout> userAbout;
    private NullableUpdate<UserSummary> userSummary;
    private NullableUpdate<Picture> profilePicture;

    private Builder(@Nonnull UserIdExt userId) {
      this.userId = userId;
    }

    public Builder userId(@Nonnull UserIdExt userId) {
      this.userId = userId;
      return this;
    }

    public Builder contactEmail(@Nullable Email contactEmail) {
      this.contactEmail = NullableUpdate.of(contactEmail);
      return this;
    }

    public Builder contactPhone(@Nullable Phone contactPhone) {
      this.contactPhone = NullableUpdate.of(contactPhone);
      return this;
    }

    public Builder about(@Nullable UserAbout userAbout) {
      this.userAbout = NullableUpdate.of(userAbout);
      return this;
    }

    public Builder summary(@Nullable UserSummary userSummary) {
      this.userSummary = NullableUpdate.of(userSummary);
      return this;
    }

    public Builder profilePicture(@Nullable Picture profilePicture) {
      this.profilePicture = NullableUpdate.of(profilePicture);
      return this;
    }

    public UserUpdateCommand build() {
      return new UserUpdateCommand(this);
    }
  }
}
