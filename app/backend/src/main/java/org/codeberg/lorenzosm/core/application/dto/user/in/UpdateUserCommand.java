/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.common.util.Update;
import org.codeberg.lorenzosm.core.domain.model.user.Email;
import org.codeberg.lorenzosm.core.domain.model.user.Phone;
import org.codeberg.lorenzosm.core.domain.model.user.Picture;
import org.codeberg.lorenzosm.core.domain.model.user.UserAbout;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserSummary;

public class UpdateUserCommand {

  private final UserId userId;
  private final Update<UserSummary> userSummary;
  private final Update<UserAbout> userAbout;
  private final Update<Picture> profilePicture;
  private final Update<Phone> contactPhone;
  private final Update<Email> contactEmail;

  private UpdateUserCommand(@Nonnull Builder builder) {
    userId = Objects.requireNonNull(builder.userId);
    userSummary = builder.userSummary;
    userAbout = builder.userAbout;
    profilePicture = builder.profilePicture;
    contactPhone = builder.contactPhone;
    contactEmail = builder.contactEmail;
  }

  public static Builder newBuilder(UserId userId) {
    return new Builder(userId);
  }

  public @Nonnull UserId userId() {
    return userId;
  }

  public @Nullable Update<UserSummary> summary() {
    return userSummary;
  }

  public @Nullable Update<UserAbout> about() {
    return userAbout;
  }

  public @Nullable Update<Picture> profilePicture() {
    return profilePicture;
  }

  public @Nullable Update<Phone> contactPhone() {
    return contactPhone;
  }

  public @Nullable Update<Email> contactEmail() {
    return contactEmail;
  }

  public static final class Builder {

    private UserId userId;
    private Update<UserSummary> userSummary;
    private Update<UserAbout> userAbout;
    private Update<Picture> profilePicture;
    private Update<Phone> contactPhone;
    private Update<Email> contactEmail;

    private Builder(UserId userId) {
      this.userId = userId;
    }

    public Builder userId(@Nonnull UserId userId) {
      this.userId = userId;
      return this;
    }

    public Builder summary(@Nullable UserSummary userSummary) {
      this.userSummary = Update.ofNullable(userSummary);
      return this;
    }

    public Builder about(@Nullable UserAbout userAbout) {
      this.userAbout = Update.ofNullable(userAbout);
      return this;
    }

    public Builder profilePicture(@Nullable Picture profilePicture) {
      this.profilePicture = Update.ofNullable(profilePicture);
      return this;
    }

    public Builder contactPhone(@Nullable Phone contactPhone) {
      this.contactPhone = Update.ofNullable(contactPhone);
      return this;
    }

    public Builder contactEmail(@Nullable Email contactEmail) {
      this.contactEmail = Update.ofNullable(contactEmail);
      return this;
    }

    public UpdateUserCommand build() {
      return new UpdateUserCommand(this);
    }
  }
}
