/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class RequestMessage {

  public static final int MAX_LENGTH = 255;

  @Size(max = MAX_LENGTH)
  @Column(name = "message", length = MAX_LENGTH)
  private @NotNull String messageText;

  protected RequestMessage() {}

  private RequestMessage(@Nonnull String messageText) {
    this.messageText = Objects.requireNonNull(messageText);
  }

  public static @Nonnull RequestMessage of(@Nonnull String messageText) {
    return new RequestMessage(messageText);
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
    if (!(o instanceof RequestMessage that)) return false;
    return Objects.equals(messageText, that.messageText);
  }

  @Override
  public String toString() {
    return messageText;
  }
}
