/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class ResourceCommentText {

  public static final int MAX_LENGTH = 255;

  @Basic(fetch = FetchType.LAZY)
  @Column(length = MAX_LENGTH)
  @Size(max = MAX_LENGTH)
  private @NotBlank String text;

  protected ResourceCommentText() {}

  public ResourceCommentText(@Nonnull String text) {
    this.text = Objects.requireNonNull(text);
  }

  public static @Nonnull ResourceCommentText of(@Nonnull String text) {
    return new ResourceCommentText(text);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(text);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceCommentText that)) return false;
    return Objects.equals(text, that.text);
  }

  @Override
  public String toString() {
    return text;
  }
}
