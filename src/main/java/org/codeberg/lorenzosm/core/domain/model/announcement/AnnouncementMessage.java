/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.announcement;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class AnnouncementMessage {

  public static final int MAX_TEXT_LENGTH = 255;

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "message", length = MAX_TEXT_LENGTH)
  private @NotBlank String messageText;

  protected AnnouncementMessage() {}

  private AnnouncementMessage(@Nonnull String messageText) {
    this.messageText = Objects.requireNonNull(messageText);
  }

  public static AnnouncementMessage of(@Nonnull String messageText) {
    Objects.requireNonNull(messageText);
    return new AnnouncementMessage(messageText);
  }

  public @Nonnull String getText() {
    return messageText;
  }
}
