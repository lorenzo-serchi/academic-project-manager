/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.assignment.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.user.HalfStep;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "AssignmentScore", description = "A score given to an assignment.")
@JsonDeserialize(builder = AssignmentScoreDto.Builder.class)
public class AssignmentScoreDto implements ApplicationDto {

  @Schema(description = "Score value.")
  @Min(value = AssignmentScore.MIN_SCORE_VALUE, message = "{score.dto.value.too_low}")
  @Max(value = AssignmentScore.MAX_SCORE_VALUE, message = "{score.dto.value.too_high}")
  @HalfStep(message = "{score.dto.value.not_half_increment}")
  private final @NotNull BigDecimal value;

  @Schema(description = "Score honors.")
  @NotNull(message = "{score.dto.honors.required}")
  private final Boolean honors;

  private AssignmentScoreDto(Builder builder) {
    value = builder.value;
    honors = builder.honors;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull BigDecimal getValue() {
    return value;
  }

  public @Nonnull Boolean getHonors() {
    return honors;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentScoreDto that)) return false;
    return Objects.equals(value, that.value) && Objects.equals(honors, that.honors);
  }

  @Override
  public int hashCode() {
    return Objects.hash(value, honors);
  }

  @JsonPOJOBuilder(withPrefix = "")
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

    public AssignmentScoreDto build() {
      return new AssignmentScoreDto(this);
    }
  }
}
