/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class TopicTitle {

  public static final int MAX_LENGTH = 250;

  @NotBlank
  @Size(max = MAX_LENGTH)
  @Column(name = "title", length = MAX_LENGTH)
  private String titleText;

  protected TopicTitle() {}

  private TopicTitle(@Nonnull String titleText) {
    Objects.requireNonNull(titleText);
    this.titleText = titleText;
  }

  public static @Nonnull TopicTitle of(@Nonnull String titleText) {
    return new TopicTitle(titleText);
  }

  public @Nonnull String getText() {
    return titleText;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(titleText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TopicTitle that)) return false;
    return Objects.equals(titleText, that.titleText);
  }

  @Override
  public String toString() {
    return titleText;
  }
}
