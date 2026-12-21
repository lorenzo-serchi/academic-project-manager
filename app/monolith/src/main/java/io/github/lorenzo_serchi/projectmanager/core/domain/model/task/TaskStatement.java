/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task;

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

  public static final int MAX_LENGTH = 2500;

  @Basic(fetch = FetchType.LAZY)
  @Size(max = MAX_LENGTH)
  @Column(name = "statement", length = MAX_LENGTH)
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

  @Override
  public int hashCode() {
    return Objects.hashCode(statementText);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TaskStatement that)) return false;
    return Objects.equals(statementText, that.statementText);
  }

  @Override
  public String toString() {
    return statementText;
  }
}
