/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class UserAbout {

  public static final int MAX_TEXT_LENGTH = 2500;

  // TODO: [performance] lazy-load this
  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "user_about", length = MAX_TEXT_LENGTH)
  private @NotNull String about;

  protected UserAbout() {}

  private UserAbout(@Nonnull String about) {
    this.about = Objects.requireNonNull(about);
  }

  public static UserAbout emptyAbout() {
    return new UserAbout("");
  }

  public static UserAbout of(@Nonnull String about) {
    return new UserAbout(about);
  }

  public @Nonnull String getText() {
    return about;
  }
}
