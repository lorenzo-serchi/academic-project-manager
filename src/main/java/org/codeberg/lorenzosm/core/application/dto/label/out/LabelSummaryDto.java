/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.label.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "LabelSummary", description = "Essential information of a label (read-only).")
@JsonDeserialize(builder = LabelSummaryDto.Builder.class)
public class LabelSummaryDto implements ApplicationDto {

  @Schema(description = "Identifier of the label.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Name of the label.", readOnly = true)
  private final @NotNull String name;

  private LabelSummaryDto(Builder builder) {
    id = builder.id;
    name = builder.name;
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

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String name;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder name(@Nonnull String name) {
      this.name = name;
      return this;
    }

    public LabelSummaryDto build() {
      return new LabelSummaryDto(this);
    }
  }
}
