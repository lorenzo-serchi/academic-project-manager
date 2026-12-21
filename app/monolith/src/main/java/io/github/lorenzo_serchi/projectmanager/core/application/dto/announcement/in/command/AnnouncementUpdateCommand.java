/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;

public class AnnouncementUpdateCommand {
  private final AnnouncementIdExt announcementId;
  private final NonNullableUpdate<AnnouncementTitle> title;
  private final NonNullableUpdate<AnnouncementMessage> message;

  private AnnouncementUpdateCommand(@Nonnull Builder builder) {
    announcementId = Objects.requireNonNull(builder.announcementId);
    title = builder.title;
    message = builder.message;
  }

  public static Builder newBuilder(@Nonnull AnnouncementIdExt announcementId) {
    return new Builder(announcementId);
  }

  public @Nonnull AnnouncementIdExt announcementId() {
    return announcementId;
  }

  public @Nullable NonNullableUpdate<AnnouncementTitle> title() {
    return title;
  }

  public @Nullable NonNullableUpdate<AnnouncementMessage> message() {
    return message;
  }

  public static final class Builder {

    private final AnnouncementIdExt announcementId;
    private NonNullableUpdate<AnnouncementTitle> title;
    private NonNullableUpdate<AnnouncementMessage> message;

    private Builder(@Nonnull AnnouncementIdExt announcementId) {
      this.announcementId = announcementId;
    }

    public Builder title(@Nonnull AnnouncementTitle title) {
      this.title = NonNullableUpdate.of(title);
      return this;
    }

    public Builder message(@Nonnull AnnouncementMessage message) {
      this.message = NonNullableUpdate.of(message);
      return this;
    }

    public AnnouncementUpdateCommand build() {
      return new AnnouncementUpdateCommand(this);
    }
  }
}
