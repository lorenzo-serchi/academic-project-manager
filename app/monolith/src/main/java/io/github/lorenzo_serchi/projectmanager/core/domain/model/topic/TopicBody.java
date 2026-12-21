/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class TopicBody {

  public static final int MAX_LENGTH = 5000;

  @Basic(fetch = FetchType.LAZY)
  @Size(max = MAX_LENGTH)
  @Column(name = "body", length = MAX_LENGTH)
  private @NotBlank String bodyText;

  protected TopicBody() {}

  private TopicBody(@Nonnull String bodyText) {
    this.bodyText = Objects.requireNonNull(bodyText);
  }

  public static @Nonnull TopicBody of(@Nonnull String bodyText) {
    return new TopicBody(bodyText);
  }

  public @Nonnull String getText() {
    return bodyText;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(bodyText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TopicBody topicBody)) return false;
    return Objects.equals(bodyText, topicBody.bodyText);
  }

  @Override
  public String toString() {
    return bodyText;
  }
}
