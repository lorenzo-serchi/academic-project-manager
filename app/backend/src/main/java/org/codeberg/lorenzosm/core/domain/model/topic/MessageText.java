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
public class MessageText {

  public static final int MAX_TEXT_LENGTH = 1000;

  @Basic(fetch = FetchType.LAZY)
  @Column(length = MAX_TEXT_LENGTH)
  @Size(max = MAX_TEXT_LENGTH)
  private @NotBlank String text;

  protected MessageText() {}

  public MessageText(@Nonnull String text) {
    this.text = Objects.requireNonNull(text);
  }

  public static @Nonnull MessageText of(@Nonnull String text) {
    return new MessageText(text);
  }

  public @Nonnull String getText() {
    return text;
  }
}
