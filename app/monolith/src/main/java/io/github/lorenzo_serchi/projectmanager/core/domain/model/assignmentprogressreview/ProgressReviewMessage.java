/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class ProgressReviewMessage {

  public static final int MAX_LENGTH = 500;

  @Size(max = MAX_LENGTH)
  @Column(name = "message", length = MAX_LENGTH)
  private @NotBlank String messageText;

  protected ProgressReviewMessage() {}

  public ProgressReviewMessage(@Nonnull String messageText) {
    this.messageText = Objects.requireNonNull(messageText);
  }

  public static @Nonnull ProgressReviewMessage of(@Nonnull String messageText) {
    return new ProgressReviewMessage(messageText);
  }

  public @Nonnull String getText() {
    return messageText;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(messageText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ProgressReviewMessage that)) return false;
    return Objects.equals(messageText, that.messageText);
  }

  @Override
  public String toString() {
    return messageText;
  }
}
