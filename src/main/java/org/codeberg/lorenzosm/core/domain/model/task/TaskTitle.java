/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class TaskTitle {

  public static final int MAX_TEXT_LENGTH = 50;

  @NotBlank
  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "title", length = MAX_TEXT_LENGTH)
  private String titleText;

  protected TaskTitle() {}

  private TaskTitle(@Nonnull String titleText) {
    this.titleText = Objects.requireNonNull(titleText);
  }

  public static TaskTitle of(@Nonnull String titleText) {
    return new TaskTitle(titleText);
  }

  public @Nonnull String getText() {
    return titleText;
  }
}
