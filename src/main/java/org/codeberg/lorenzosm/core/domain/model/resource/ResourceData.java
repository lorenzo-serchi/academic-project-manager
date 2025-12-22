/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class ResourceData {

  public static final int MAX_MEDIA_TYPE_LENGTH = 50;

  // FIXME: [performance] this not be guaranteed to be lazy loaded
  // (https://stackoverflow.com/a/2615366)
  // TODO: add a size limit
  @Basic(fetch = FetchType.LAZY)
  @NotNull
  private byte[] bytes;

  @Size(max = MAX_MEDIA_TYPE_LENGTH)
  @Column(length = MAX_MEDIA_TYPE_LENGTH)
  private @NotBlank String mediaType;

  private int size;

  protected ResourceData(){}

  private ResourceData(@Nonnull byte[] bytes, @Nonnull String mediaType) {
    this.bytes = bytes.clone();
    this.mediaType = Objects.requireNonNull(mediaType);
    this.size = bytes.length;
  }

  public static ResourceData of(@Nonnull byte[] bytes, @Nonnull String mediaType) {
    return new ResourceData(bytes, mediaType);
  }

  public @Nonnull byte[] getBytes() {
    return bytes;
  }

  public @Nonnull String getMediaType() {
    return mediaType;
  }

  public int getSize() {
    return size;
  }
}
