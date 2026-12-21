/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.ResourceCommentCapabilities;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ResourceComment", description = "A comment on a resource.")
@JsonDeserialize(builder = ResourceCommentDto.Builder.class)
public class ResourceCommentDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String TEXT_KEY = "text";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String MODIFIED_AT_KEY = "modifiedAt";
  public static final String CREATOR_KEY = "creator";

  @Schema(description = "Identifier of the comment.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Text of the comment.")
  @JsonProperty(TEXT_KEY)
  private final @NotNull String text;

  @Schema(description = "Creation date of the comment.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(
      description = "Last modification date of the message.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(MODIFIED_AT_KEY)
  private final Instant modifiedAt;

  // TODO [api] [feature] add seenAt, seenBy, seenByCount optional fields

  @Schema(description = "Creator of the comment (with user information included).", readOnly = true)
  @JsonProperty(CREATOR_KEY)
  private final @NotNull SpaceMemberDto creator;

  @JsonIgnore private final ResourceCommentCapabilities<DomainCapability> domainCapabilities;

  private ResourceCommentDto(@Nonnull Builder builder) {
    id = builder.id;
    text = builder.text;
    createdAt = builder.createdAt;
    modifiedAt = builder.modifiedAt;
    creator = builder.creator;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull String text() {
    return text;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable Instant modifiedAt() {
    return modifiedAt;
  }

  public @Nonnull SpaceMemberDto creator() {
    return creator;
  }

  public @Nullable ResourceCommentCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, text, createdAt, modifiedAt, creator, domainCapabilities);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceCommentDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(text, that.text)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(modifiedAt, that.modifiedAt)
        && Objects.equals(creator, that.creator)
        && Objects.equals(domainCapabilities, that.domainCapabilities);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String text;
    private Instant createdAt;
    private Instant modifiedAt;
    private SpaceMemberDto creator;
    private ResourceCommentCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(TEXT_KEY)
    public Builder text(@Nonnull String text) {
      this.text = text;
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

    @JsonProperty(CREATOR_KEY)
    public Builder creator(@Nonnull SpaceMemberDto creator) {
      this.creator = creator;
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nonnull ResourceCommentCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public @Nonnull ResourceCommentDto build() {
      return new ResourceCommentDto(this);
    }
  }
}
