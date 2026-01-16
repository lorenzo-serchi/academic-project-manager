/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.label.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "LabelSummary", description = "Essential information of a label (read-only).")
@JsonDeserialize(builder = LabelSummaryDto.Builder.class)
public class LabelSummaryDto implements ApplicationDto {

  @Schema(description = "Identifier of the label.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Name of the label.", readOnly = true)
  private final @NotNull String name;

  @Schema(description = "Color of the label in ARGB hexadecimal format.", readOnly = true)
  private final @NotNull String color;

  private LabelSummaryDto(Builder builder) {
    id = builder.id;
    name = builder.name;
    color = builder.color;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getName() {
    return name;
  }

  public @Nonnull String getColor() {
    return color;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof LabelSummaryDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && Objects.equals(color, that.color);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name, color);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String name;
    private String color;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder name(@Nonnull String name) {
      this.name = name;
      return this;
    }

    public Builder color(@Nonnull String color) {
      this.color = color;
      return this;
    }

    public LabelSummaryDto build() {
      return new LabelSummaryDto(this);
    }
  }
}
