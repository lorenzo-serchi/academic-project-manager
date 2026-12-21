/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class FaqQuestion {

  public static final int MAX_LENGTH = 50;

  @Size(max = MAX_LENGTH)
  @Column(name = "question", length = MAX_LENGTH)
  private @NotBlank String questionText;

  protected FaqQuestion() {}

  private FaqQuestion(@Nonnull String questionText) {
    this.questionText = Objects.requireNonNull(questionText);
  }

  public static @Nonnull FaqQuestion of(@Nonnull String questionText) {
    Objects.requireNonNull(questionText);
    return new FaqQuestion(questionText);
  }

  public @Nonnull String getText() {
    return questionText;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(questionText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof FaqQuestion that)) return false;
    return Objects.equals(questionText, that.questionText);
  }

  @Override
  public String toString() {
    return questionText;
  }
}
