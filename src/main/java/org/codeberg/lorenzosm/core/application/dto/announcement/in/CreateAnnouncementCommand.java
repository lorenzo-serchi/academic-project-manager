/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.announcement.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementMessage;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementTitle;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

public class CreateAnnouncementCommand {

  private final SpaceId spaceId;
  private final AnnouncementTitle title;
  private final AnnouncementMessage message;

  private CreateAnnouncementCommand(@Nonnull Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    title = Objects.requireNonNull(builder.title);
    message = Objects.requireNonNull(builder.message);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }

  public @Nonnull AnnouncementTitle title() {
    return title;
  }

  public @Nonnull AnnouncementMessage message() {
    return message;
  }

  public static final class Builder {

    private SpaceId spaceId;
    private AnnouncementTitle title;
    private AnnouncementMessage message;

    private Builder() {
    }

    public Builder spaceId(@Nonnull SpaceId spaceId) {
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

    public CreateAnnouncementCommand build() {
      return new CreateAnnouncementCommand(this);
    }
  }
}
