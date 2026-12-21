/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.HalfStep;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "AssignmentScore", description = "A score given to an assignment.")
public class AssignmentScoreDto implements ApplicationDto {

  public static final String VALUE_KEY = "value";
  public static final String HONORS_KEY = "honors";

  @Schema(description = "Score value.")
  @JsonProperty(VALUE_KEY)
  @Min(value = AssignmentScore.MIN_SCORE_VALUE, message = "{score.dto.value.too_low}")
  @Max(value = AssignmentScore.MAX_SCORE_VALUE, message = "{score.dto.value.too_high}")
  @HalfStep(message = "{score.dto.value.not_half_increment}")
  private final @NotNull BigDecimal value;

  @Schema(description = "Score honors.")
  @JsonProperty(HONORS_KEY)
  @NotNull(message = "{score.dto.honors.required}")
  private final Boolean honors;

  private AssignmentScoreDto(@Nonnull Builder builder) {
    value = builder.value;
    honors = builder.honors;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull BigDecimal value() {
    return value;
  }

  public @Nonnull Boolean honors() {
    return honors;
  }

  @Override
  public int hashCode() {
    return Objects.hash(value, honors);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentScoreDto that)) return false;
    return Objects.equals(value, that.value) && Objects.equals(honors, that.honors);
  }

  public static final class Builder {
    private BigDecimal value;
    private Boolean honors;

    private Builder() {}

    public Builder value(@Nonnull BigDecimal value) {
      this.value = value;
      return this;
    }

    public Builder honors(@Nonnull Boolean honors) {
      this.honors = honors;
      return this;
    }

    public @Nonnull AssignmentScoreDto build() {
      return new AssignmentScoreDto(this);
    }
  }
}
