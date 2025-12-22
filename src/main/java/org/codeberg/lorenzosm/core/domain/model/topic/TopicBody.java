/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.topic;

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

  public static final int MAX_TEXT_LENGTH = 500;

  @Basic(fetch = FetchType.LAZY)
  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "body", length = MAX_TEXT_LENGTH)
  private @NotBlank String bodyText;

  protected TopicBody() {}

  private TopicBody(@Nonnull String bodyText) {
    this.bodyText = Objects.requireNonNull(bodyText);
  }

  public static TopicBody of(@Nonnull String bodyText) {
    return new TopicBody(bodyText);
  }

  private @Nonnull String getText() {
    return bodyText;
  }
}
