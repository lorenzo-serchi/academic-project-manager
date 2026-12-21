/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq;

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

  public static final int MAX_LENGTH = 2500;

  @Basic(fetch = FetchType.LAZY)
  @Size(max = MAX_LENGTH)
  @Column(name = "answer", length = MAX_LENGTH)
  private @NotBlank String answerText;

  protected FaqAnswer() {}

  private FaqAnswer(@Nonnull String answerText) {
    this.answerText = Objects.requireNonNull(answerText);
  }

  public static @Nonnull FaqAnswer of(@Nonnull String answerText) {
    Objects.requireNonNull(answerText);
    return new FaqAnswer(answerText);
  }

  public @Nonnull String getText() {
    return answerText;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(answerText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof FaqAnswer faqAnswer)) return false;
    return Objects.equals(answerText, faqAnswer.answerText);
  }

  @Override
  public String toString() {
    return answerText;
  }
}
