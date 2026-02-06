/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.faq;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class FaqQuestion {

  public static final int MAX_TEXT_LENGTH = 50;

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "question", length = MAX_TEXT_LENGTH)
  private @NotBlank String questionText;

  protected FaqQuestion() {}

  private FaqQuestion(@Nonnull String questionText) {
    this.questionText = Objects.requireNonNull(questionText);
  }

  public static FaqQuestion of(@Nonnull String questionText) {
    Objects.requireNonNull(questionText);
    return new FaqQuestion(questionText);
  }

  public @Nonnull String getText() {
    return questionText;
  }
}
