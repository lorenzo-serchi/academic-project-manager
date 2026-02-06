/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.Objects;

@Embeddable
public class Picture {

  // TODO: make this a byte[] (or a Blob) to allow uploading pictures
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
}
