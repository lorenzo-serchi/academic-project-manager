/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.label.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "LabelSummary", description = "Essential information of a label (read-only).")
@JsonDeserialize(builder = LabelSummaryDto.Builder.class)
public class LabelSummaryDto implements ApplicationDto {

  @Schema(description = "Identifier of the label.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Name of the label.", readOnly = true)
  private final @NotNull String name;

  @Schema(description = "Description of the label.", readOnly = true)
  private final @NotNull String description;

  @Schema(description = "Color of the label in RGB hexadecimal format.", readOnly = true)
  private final @NotNull String color;

  @Schema(description = "Number of children of the label.", readOnly = true)
  private final @NotNull Integer childrenCount;

  @Schema(description = "Identifier of the parent label.", readOnly = true)
  private final String parentLabelId;

  @Schema(
      description = "Summary information of the children labels. (Optional field)",
      readOnly = true)
  private final Set<LabelSummaryDto> childrenLabels;

  private LabelSummaryDto(Builder builder) {
    id = builder.id;
    name = builder.name;
    description = builder.description;
    color = builder.color;
    childrenCount = builder.childrenCount;
    parentLabelId = builder.parentLabelId;
    childrenLabels = builder.childrenLabels;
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

  public @Nonnull String getDescription() {
    return description;
  }

  public @Nonnull String getColor() {
    return color;
  }

  public @Nonnull Integer getChildrenCount() {
    return childrenCount;
  }

  public @Nullable String getParentLabelId() {
    return parentLabelId;
  }

  public @Nullable Set<LabelSummaryDto> getChildrenLabels() {
    return childrenLabels;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof LabelSummaryDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && Objects.equals(description, that.description)
        && Objects.equals(color, that.color)
        && Objects.equals(childrenCount, that.childrenCount)
        && Objects.equals(parentLabelId, that.parentLabelId)
        && Objects.equals(childrenLabels, that.childrenLabels);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name, description, color, childrenCount, parentLabelId, childrenLabels);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String name;
    private String description;
    private String color;
    private Integer childrenCount;
    private String parentLabelId;
    private Set<LabelSummaryDto> childrenLabels;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder name(@Nonnull String name) {
      this.name = name;
      return this;
    }

    public Builder description(@Nonnull String description) {
      this.description = description;
      return this;
    }

    public Builder color(@Nonnull String color) {
      this.color = color;
      return this;
    }

    public Builder childrenCount(@Nonnull Integer childrenCount) {
      this.childrenCount = childrenCount;
      return this;
    }

    public Builder parentLabelId(@Nullable String parentLabelId) {
      this.parentLabelId = parentLabelId;
      return this;
    }

    public Builder childrenLabels(@Nullable Set<LabelSummaryDto> childrenLabels) {
      this.childrenLabels = childrenLabels;
      return this;
    }

    public LabelSummaryDto build() {
      return new LabelSummaryDto(this);
    }
  }
}
