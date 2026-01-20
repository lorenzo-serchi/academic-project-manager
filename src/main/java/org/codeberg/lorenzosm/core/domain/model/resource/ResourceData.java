/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class ResourceData {

  public static final int MAX_BYTES = 25 * 1024 * 1024;
  public static final int MAX_MEDIA_TYPE_LENGTH = 50;

  // FIXME: [performance] this not be guaranteed to be lazy loaded
  // (https://stackoverflow.com/a/2615366)
  // TODO: this https://docs.hibernate.org/orm/7.2/userguide/html_single/#basic-lob mentions an
  // issue with PostgreSQL's jdbc driver to get LOBs to work.
  @Lob
  @Basic(fetch = FetchType.LAZY)
  @Column(length = MAX_BYTES)
  @Size(max = MAX_BYTES)
  private @NotNull byte[] bytes;

  // TODO: should there be a restriction on allowed Media Types?
  @Size(max = MAX_MEDIA_TYPE_LENGTH)
  @Column(length = MAX_MEDIA_TYPE_LENGTH)
  private @NotBlank String mediaType;

  private int size;

  protected ResourceData() {}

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
