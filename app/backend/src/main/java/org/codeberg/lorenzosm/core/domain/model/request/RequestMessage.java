/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class RequestMessage {

  public static final int MAX_TEXT_LENGTH = 255;

  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "message", length = MAX_TEXT_LENGTH)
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
}
