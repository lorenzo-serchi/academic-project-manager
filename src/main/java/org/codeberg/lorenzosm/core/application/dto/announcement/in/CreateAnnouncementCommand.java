/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.announcement.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementMessage;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public class CreateAnnouncementCommand {

  private final SpaceId spaceId;
  private final UserId creatorId;
  private final String title;
  private final AnnouncementMessage message;

  private CreateAnnouncementCommand(@Nonnull Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    creatorId = Objects.requireNonNull(builder.creatorId);
    title = Objects.requireNonNull(builder.title);
    message = builder.message;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }

  public @Nonnull UserId creatorId() {
    return creatorId;
  }

  public @Nonnull String title() {
    return title;
  }

  public @Nullable AnnouncementMessage message() {
    return message;
  }

  public static final class Builder {

    private SpaceId spaceId;
    private UserId creatorId;
    private String title;
    private AnnouncementMessage message;

    private Builder() {
    }

    public Builder spaceId(@Nonnull SpaceId spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder creatorId(@Nonnull UserId creatorId) {
      this.creatorId = creatorId;
      return this;
    }

    public Builder title(@Nonnull String title) {
      this.title = title;
      return this;
    }

    public Builder message(@Nullable AnnouncementMessage message) {
      this.message = message;
      return this;
    }

    public CreateAnnouncementCommand build() {
      return new CreateAnnouncementCommand(this);
    }
  }
}
