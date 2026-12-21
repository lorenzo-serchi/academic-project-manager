/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class AnnouncementMessage {

  public static final int MAX_LENGTH = 255;

  @Size(max = MAX_LENGTH)
  @Column(name = "message", length = MAX_LENGTH)
  private @NotBlank String messageText;

  protected AnnouncementMessage() {}

  private AnnouncementMessage(@Nonnull String messageText) {
    this.messageText = Objects.requireNonNull(messageText);
  }

  public static @Nonnull AnnouncementMessage of(@Nonnull String messageText) {
    Objects.requireNonNull(messageText);
    return new AnnouncementMessage(messageText);
  }

  public @Nonnull String getText() {
    return messageText;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(messageText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AnnouncementMessage that)) return false;
    return Objects.equals(messageText, that.messageText);
  }

  @Override
  public String toString() {
    return messageText;
  }
}
