/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class TaskStatement {

  public static final int MAX_TEXT_LENGTH = 2500;

  @Basic(fetch = FetchType.LAZY)
  @Size(max = MAX_TEXT_LENGTH)
  @Column(name = "statement", length = MAX_TEXT_LENGTH)
  private @NotBlank String statementText;

  protected TaskStatement() {}

  private TaskStatement(@Nonnull String statementText) {
    this.statementText = Objects.requireNonNull(statementText);
  }

  public static TaskStatement of(@Nonnull String statementText) {
    return new TaskStatement(statementText);
  }

  public @Nonnull String getText() {
    return statementText;
  }
}
