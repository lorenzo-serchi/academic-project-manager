/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Label", description = "A label in a space.")
@JsonDeserialize(builder = LabelDto.Builder.class)
public class LabelDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String NAME_KEY = "name";
  public static final String DESCRIPTION_KEY = "description";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String MODIFIED_AT_KEY = "modifiedAt";
  public static final String COLOR_KEY = "color";
  public static final String CHILDREN_COUNT_KEY = "childrenCount";
  // optional fields
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String PARENT_LABEL_ID_KEY = "parentLabelId";
  public static final String ANCESTORS_KEY = "ancestors";
  public static final String CHILDREN_KEY = "children";

  @Schema(description = "Identifier of the label.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Name of the label.")
  @JsonProperty(NAME_KEY)
  @NotBlank(message = "{label.dto.name.blank}")
  @Size(max = LabelName.MAX_LENGTH, message = "{label.dto.name.too_long}")
  @Pattern(regexp = LabelName.ALLOWED_REGEX, message = "{label.dto.name.invalid}")
  private final String name;

  @Schema(description = "Description of the label.")
  @JsonProperty(DESCRIPTION_KEY)
  @Size(max = LabelDescription.MAX_LENGTH, message = "{label.dto.description.too_long}")
  private final @NotNull String description;

  @Schema(description = "Creation date of the label.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(
      description = "Last modification date of the label.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(MODIFIED_AT_KEY)
  private final Instant modifiedAt;

  @Schema(description = "Color of the label in RGB hexadecimal format.")
  @JsonProperty(COLOR_KEY)
  private final @NotNull String color;

  @Schema(description = "Number of children.", required = true, readOnly = true)
  @JsonProperty(CHILDREN_COUNT_KEY)
  private final @NotNull Byte childrenCount;

  @Schema(
      description = "Identifier of the space the label belongs to (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> spaceId;

  @Schema(
      description = "Identifier of the parent label (optional field).",
      implementation = String.class,
      nullable = true)
  @JsonProperty(PARENT_LABEL_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  // TODO [api] add validation (to allow patching)
  private final NullableOptionalField<String> parentLabelId;

  @Schema(
      description = "Ancestor labels (optional field).",
      implementation = LabelsCursoredPageDto.class,
      readOnly = true)
  @JsonProperty(ANCESTORS_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid LabelDto>> ancestors;

  @Schema(
      description = "Children labels (optional field).",
      implementation = LabelsCursoredPageDto.class,
      readOnly = true)
  @JsonProperty(CHILDREN_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid LabelDto>> children;

  // TODO [api] add usageStatistics (optional field)

  @JsonIgnore private final LabelCapabilities<DomainCapability> domainCapabilities;

  private LabelDto(@Nonnull Builder builder) {
    id = builder.id;
    name = builder.name;
    description = builder.description;
    createdAt = builder.createdAt;
    modifiedAt = builder.modifiedAt;
    color = builder.color;
    childrenCount = builder.childrenCount;
    spaceId = builder.spaceId;
    parentLabelId = builder.parentLabelId;
    ancestors = builder.ancestors;
    children = builder.children;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull String name() {
    return name;
  }

  public @Nonnull String description() {
    return description;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable Instant modifiedAt() {
    return modifiedAt;
  }

  public @Nonnull String color() {
    return color;
  }

  public @Nonnull Byte childrenCount() {
    return childrenCount;
  }

  public @Nullable NonNullableOptionalField<String> spaceId() {
    return spaceId;
  }

  public @Nullable NullableOptionalField<String> parentLabelId() {
    return parentLabelId;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<LabelDto>> ancestors() {
    return ancestors;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<LabelDto>> children() {
    return children;
  }

  public @Nullable LabelCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        name,
        description,
        createdAt,
        modifiedAt,
        color,
        childrenCount,
        spaceId,
        parentLabelId,
        ancestors,
        children,
        domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof LabelDto labelDto)) return false;
    return Objects.equals(id, labelDto.id)
        && Objects.equals(name, labelDto.name)
        && Objects.equals(description, labelDto.description)
        && Objects.equals(createdAt, labelDto.createdAt)
        && Objects.equals(modifiedAt, labelDto.modifiedAt)
        && Objects.equals(color, labelDto.color)
        && Objects.equals(childrenCount, labelDto.childrenCount)
        && Objects.equals(spaceId, labelDto.spaceId)
        && Objects.equals(parentLabelId, labelDto.parentLabelId)
        && Objects.equals(ancestors, labelDto.ancestors)
        && Objects.equals(children, labelDto.children)
        && Objects.equals(domainCapabilities, labelDto.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String name;
    private String description;
    private Instant createdAt;
    private Instant modifiedAt;
    private String color;
    private Byte childrenCount;
    private NonNullableOptionalField<String> spaceId;
    private NullableOptionalField<String> parentLabelId;
    private NonNullableOptionalField<CursoredPageDto<LabelDto>> children;
    private NonNullableOptionalField<CursoredPageDto<LabelDto>> ancestors;
    private LabelCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(NAME_KEY)
    public Builder name(@Nonnull String name) {
      this.name = name;
      return this;
    }

    @JsonProperty(DESCRIPTION_KEY)
    public Builder description(@Nonnull String description) {
      this.description = description;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(MODIFIED_AT_KEY)
    public Builder modifiedAt(@Nullable Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    @JsonProperty(COLOR_KEY)
    public Builder color(@Nonnull String color) {
      this.color = color;
      return this;
    }

    @JsonProperty(CHILDREN_COUNT_KEY)
    public Builder childrenCount(@Nonnull Byte childrenCount) {
      this.childrenCount = childrenCount;
      return this;
    }

    @JsonProperty(SPACE_ID_KEY)
    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = OptionalField.of(spaceId);
      return this;
    }

    @JsonProperty(PARENT_LABEL_ID_KEY)
    public Builder parentLabelId(@Nullable String parentLabelId) {
      this.parentLabelId = OptionalField.ofNullable(parentLabelId);
      return this;
    }

    @JsonProperty(ANCESTORS_KEY)
    public Builder ancestors(@Nonnull CursoredPageDto<LabelDto> ancestors) {
      this.ancestors = OptionalField.of(ancestors);
      return this;
    }

    @JsonProperty(CHILDREN_COUNT_KEY)
    public Builder children(@Nonnull CursoredPageDto<LabelDto> children) {
      this.children = OptionalField.of(children);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nonnull LabelCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public LabelDto build() {
      return new LabelDto(this);
    }
  }
}
