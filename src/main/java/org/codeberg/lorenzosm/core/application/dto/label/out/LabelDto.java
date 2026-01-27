/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.label.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.domain.model.label.LabelDescription;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

// TODO: add usageCount
@Schema(name = "Label", description = "A label in a space.")
@JsonDeserialize(builder = LabelDto.Builder.class)
public class LabelDto implements ApplicationDto {

  @Schema(description = "Identifier of the label.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Identifier of the space the label belongs to.", readOnly = true)
  private final @NotNull String spaceId;

  @Schema(description = "Name of the label.")
  @NotBlank(message = "{label.dto.name.blank}")
  @Size(max = LabelName.MAX_TEXT_LENGTH, message = "{label.dto.name.too_long}")
  private final String name;

  @Schema(description = "Description of the label.")
  @Size(max = LabelDescription.MAX_TEXT_LENGTH, message = "{label.dto.description.too_long}")
  private final @NotNull String description;

  @Schema(description = "Creation date of the label.", readOnly = true)
  private final @NotNull Instant createdAt;

  @Schema(description = "Last modified date of the label.", readOnly = true)
  private final @NotNull Instant modifiedAt;

  @Schema(description = "Color of the label in RGB hexadecimal format.")
  private final @NotNull String color;

  @Schema(description = "Summary information of the parent label.", readOnly = true)
  private final LabelSummaryDto parentLabel;

  @Schema(description = "Summary information of the children labels.", readOnly = true)
  private final @NotNull Set<LabelSummaryDto> childrenLabels;

  private LabelDto(Builder builder) {
    id = builder.id;
    spaceId = builder.spaceId;
    name = builder.name;
    description = builder.description;
    createdAt = builder.createdAt;
    modifiedAt = builder.modifiedAt;
    color = builder.color;
    parentLabel = builder.parentLabel;
    childrenLabels = builder.childrenLabels;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getSpaceId() {
    return spaceId;
  }

  public @Nonnull String getName() {
    return name;
  }

  public @Nonnull String getDescription() {
    return description;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nullable LabelSummaryDto getParentLabel() {
    return parentLabel;
  }

  public @Nonnull String getColor() {
    return color;
  }

  public @Nonnull Set<LabelSummaryDto> getChildrenLabels() {
    return childrenLabels;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof LabelDto labelDto)) return false;
    return Objects.equals(id, labelDto.id)
        && Objects.equals(spaceId, labelDto.spaceId)
        && Objects.equals(name, labelDto.name)
        && Objects.equals(description, labelDto.description)
        && Objects.equals(createdAt, labelDto.createdAt)
        && Objects.equals(modifiedAt, labelDto.modifiedAt)
        && Objects.equals(color, labelDto.color)
        && Objects.equals(parentLabel, labelDto.parentLabel)
        && Objects.equals(childrenLabels, labelDto.childrenLabels);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id, spaceId, name, description, createdAt, modifiedAt, color, parentLabel, childrenLabels);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String spaceId;
    private String name;
    private String description;
    private Instant createdAt;
    private Instant modifiedAt;
    private String color;
    private LabelSummaryDto parentLabel;
    private Set<LabelSummaryDto> childrenLabels;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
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

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder modifiedAt(@Nonnull Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    public Builder color(@Nonnull String color) {
      this.color = color;
      return this;
    }

    public Builder parentLabel(@Nullable LabelSummaryDto parentLabel) {
      this.parentLabel = parentLabel;
      return this;
    }

    public Builder childrenLabels(@Nonnull Set<LabelSummaryDto> childrenLabels) {
      this.childrenLabels = childrenLabels;
      return this;
    }

    public LabelDto build() {
      return new LabelDto(this);
    }
  }
}
