/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Arrays;
import java.util.Objects;
import java.util.StringJoiner;
import org.hibernate.annotations.LazyGroup;

@Embeddable
public class ResourceData {

  public static final int MAX_BYTES = 25 * (1 << 20);
  public static final int MEDIA_TYPE_MAX_LENGTH = 50;

  // TODO [portability] use an external object storage instead (e.g., SeaweedFS)
  // FIXME [portability] @LazyGroup is a Hibernate specific annotation.
  //  (see: https://docs.hibernate.org/orm/7.2/userguide/html_single/#BytecodeEnhancement)
  @Basic(fetch = FetchType.LAZY)
  @LazyGroup("lobs")
  @Column(length = MAX_BYTES)
  @Size(max = MAX_BYTES)
  private @NotNull byte[] bytes;

  @Size(max = MEDIA_TYPE_MAX_LENGTH)
  @Column(length = MEDIA_TYPE_MAX_LENGTH)
  private @NotBlank String mediaType;

  private int size;

  protected ResourceData() {}

  private ResourceData(@Nonnull byte[] bytes, @Nonnull String mediaType) {
    this.bytes = Objects.requireNonNull(bytes).clone();
    this.mediaType = Objects.requireNonNull(mediaType);
    this.size = bytes.length;
  }

  public static @Nonnull ResourceData of(@Nonnull byte[] bytes, @Nonnull String mediaType) {
    return new ResourceData(bytes, mediaType);
  }

  public @Nonnull byte[] getBytes() {
    return bytes;
  }

  public @Nonnull String getMediaType() {
    return mediaType;
  }

  /** Size in bytes. */
  public int getSize() {
    return size;
  }

  @Override
  public int hashCode() {
    return Objects.hash(Arrays.hashCode(bytes), mediaType, size);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceData that)) return false;
    return size == that.size
        && Objects.deepEquals(bytes, that.bytes)
        && Objects.equals(mediaType, that.mediaType);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", ResourceData.class.getSimpleName() + "[", "]")
        .add("bytes=" + Arrays.toString(bytes))
        .add("mediaType='" + mediaType + "'")
        .add("size=" + size)
        .toString();
  }
}
