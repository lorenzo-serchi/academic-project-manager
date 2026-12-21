/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.StringJoiner;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.HalfStep;

@Embeddable
public class AssignmentScore {

  public static final int MIN_SCORE_VALUE = 0;
  public static final int MAX_SCORE_VALUE = 30;
  private static final BigDecimal MAX_SCORE_VALUE_BIG_DECIMAL = BigDecimal.valueOf(MAX_SCORE_VALUE);

  @HalfStep
  @NotNull
  @Min(value = MIN_SCORE_VALUE)
  @Max(value = MAX_SCORE_VALUE)
  private BigDecimal value;

  @Transient private BigDecimal normalizedValue;

  private boolean honors;

  protected AssignmentScore() {}

  private AssignmentScore(@Nonnull BigDecimal value, boolean honors) {
    this.value = Objects.requireNonNull(value);
    this.honors = honors;
    if (honors && this.value.compareTo(MAX_SCORE_VALUE_BIG_DECIMAL) != 0) {
      throw AssignmentException.ofScoreNonMaxWithHonors();
    }
  }

  private AssignmentScore(@Nonnull Builder builder) {
    this(builder.score, builder.honors);
  }

  public static @Nonnull Builder of(@Nonnull BigDecimal score) {
    return new Builder(score);
  }

  public @Nonnull BigDecimal getValue() {
    return getNormalizedValue();
  }

  public boolean getHonors() {
    return honors;
  }

  @Override
  public int hashCode() {
    return Objects.hash(getNormalizedValue(), honors);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentScore that)) return false;
    return honors == that.honors && Objects.equals(getNormalizedValue(), that.getNormalizedValue());
  }

  @Override
  public String toString() {
    return new StringJoiner(",")
        .add("value=" + getNormalizedValue())
        .add("honors=" + honors)
        .toString();
  }

  private @Nonnull BigDecimal getNormalizedValue() {
    if (normalizedValue == null) {
      normalizedValue = value.stripTrailingZeros();
    }
    return normalizedValue;
  }

  public static final class Builder {

    private final BigDecimal score;
    private boolean honors = false;

    private Builder(@Nonnull BigDecimal score) {
      this.score = score;
    }

    public Builder withHonors(boolean honors) {
      this.honors = honors;
      return this;
    }

    public @Nonnull AssignmentScore build() {
      return new AssignmentScore(this);
    }
  }
}
