/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class SpaceMemberAbout {

  public static final int MAX_LENGTH = 500;

  @Size(max = MAX_LENGTH)
  @Column(name = "space_member_about", length = MAX_LENGTH)
  private @NotNull String about;

  protected SpaceMemberAbout() {}

  private SpaceMemberAbout(@Nonnull String about) {
    this.about = Objects.requireNonNull(about);
  }

  public static SpaceMemberAbout emptyAbout() {
    return new SpaceMemberAbout("");
  }

  public static SpaceMemberAbout of(@Nonnull String about) {
    return new SpaceMemberAbout(about);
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
    if (!(o instanceof SpaceMemberAbout that)) return false;
    return Objects.equals(about, that.about);
  }

  @Override
  public String toString() {
    return about;
  }
}
