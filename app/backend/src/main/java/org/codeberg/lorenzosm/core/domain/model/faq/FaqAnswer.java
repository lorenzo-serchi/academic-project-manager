/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.faq;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class FaqAnswer {

  public static final int MAX_TEXT_LENGTH = 2500;

  @Basic(fetch = FetchType.LAZY)
  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "answer", length = MAX_TEXT_LENGTH)
  private @NotBlank String answerText;

  protected FaqAnswer() {}

  private FaqAnswer(@Nonnull String answerText) {
    this.answerText = Objects.requireNonNull(answerText);
  }

  public static FaqAnswer of(@Nonnull String answerText) {
    Objects.requireNonNull(answerText);
    return new FaqAnswer(answerText);
  }

  public @Nonnull String getText() {
    return answerText;
  }
}
