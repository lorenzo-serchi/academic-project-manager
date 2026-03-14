/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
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
public class AnnouncementTitle {

  public static final int MAX_TEXT_LENGTH = 90;

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "title", length = MAX_TEXT_LENGTH)
  private @NotBlank String titleText;

  protected AnnouncementTitle() {}

  private AnnouncementTitle(@Nonnull String text) {
    this.titleText = Objects.requireNonNull(text);
  }

  public static @Nonnull AnnouncementTitle of(@Nonnull String text) {
    Objects.requireNonNull(text);
    return new AnnouncementTitle(text);
  }

  public @Nonnull String getText() {
    return titleText;
  }
}
