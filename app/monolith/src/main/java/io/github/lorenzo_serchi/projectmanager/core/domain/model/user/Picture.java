/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.Objects;

@Embeddable
public class Picture {

  // TODO [feature] this should point to an external object storage URI
  @Column(name = "profile_picture_url")
  private @NotNull URI url;

  protected Picture() {}

  private Picture(@Nonnull URI url) {
    this.url = Objects.requireNonNull(url);
  }

  public static Picture of(@Nonnull URI profilePictureUrl) {
    return new Picture(profilePictureUrl);
  }

  public @Nonnull URI getUrl() {
    return url;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(url);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Picture picture)) return false;
    return Objects.equals(url, picture.url);
  }

  @Override
  public String toString() {
    return url.toString();
  }
}
