/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;

public class AnnouncementCreationCommand {

  private final SpaceIdExt spaceId;
  private final AnnouncementTitle title;
  private final AnnouncementMessage message;

  private AnnouncementCreationCommand(@Nonnull Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    title = Objects.requireNonNull(builder.title);
    message = Objects.requireNonNull(builder.message);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull AnnouncementTitle title() {
    return title;
  }

  public @Nonnull AnnouncementMessage message() {
    return message;
  }

  public static final class Builder {

    private SpaceIdExt spaceId;
    private AnnouncementTitle title;
    private AnnouncementMessage message;

    private Builder() {}

    public Builder spaceId(@Nonnull SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder title(@Nonnull AnnouncementTitle title) {
      this.title = title;
      return this;
    }

    public Builder message(@Nonnull AnnouncementMessage message) {
      this.message = message;
      return this;
    }

    public AnnouncementCreationCommand build() {
      return new AnnouncementCreationCommand(this);
    }
  }
}
