/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class UserAbout {

  public static final int MAX_LENGTH = 2500;

  @Size(max = MAX_LENGTH)
  @Column(name = "user_about", length = MAX_LENGTH)
  private @NotNull String about;

  protected UserAbout() {}

  private UserAbout(@Nonnull String about) {
    this.about = Objects.requireNonNull(about);
  }

  public static @Nonnull UserAbout emptyAbout() {
    return new UserAbout("");
  }

  public static @Nonnull UserAbout of(@Nonnull String about) {
    return new UserAbout(about);
  }

  public @Nonnull String getText() {
    return about;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(about);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof UserAbout userAbout)) return false;
    return Objects.equals(about, userAbout.about);
  }

  @Override
  public String toString() {
    return about;
  }
}
