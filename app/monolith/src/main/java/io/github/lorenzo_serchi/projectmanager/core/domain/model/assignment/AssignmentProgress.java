/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.Objects;

@Embeddable
public class AssignmentProgress implements Comparable<AssignmentProgress> {

  public static final int MIN_PROGRESS_PERCENTAGE = 0;
  public static final int MAX_PROGRESS_PERCENTAGE = 100;

  @Min(value = MIN_PROGRESS_PERCENTAGE)
  @Max(value = MAX_PROGRESS_PERCENTAGE)
  private byte percentage;

  protected AssignmentProgress() {}

  private AssignmentProgress(byte percentage) {
    this.percentage = percentage;
  }

  public static @Nonnull AssignmentProgress of(byte percentage) {
    return new AssignmentProgress(percentage);
  }

  public static @Nonnull AssignmentProgress emptyProgress() {
    return new AssignmentProgress((byte) 0);
  }

  public byte getPercentage() {
    return percentage;
  }

  @Override
  public int compareTo(@Nonnull AssignmentProgress progress) {
    return Byte.compare(percentage, progress.percentage);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(percentage);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentProgress that)) {
      return false;
    }
    return percentage == that.percentage;
  }

  @Override
  public String toString() {
    return String.valueOf(percentage);
  }
}
