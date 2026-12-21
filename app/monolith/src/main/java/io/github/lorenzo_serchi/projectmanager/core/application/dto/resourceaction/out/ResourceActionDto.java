/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.out;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ResourceAction", description = "An action performed on a resource.")
public class ResourceActionDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String TYPE_KEY = "type";
  public static final String RESOURCE_ID_KEY = "resourceId";
  public static final String OLD_PARENT_ID_KEY = "oldParentId";
  public static final String OLD_NAME_KEY = "oldName";
  public static final String NEW_PARENT_ID_KEY = "newParentId";
  public static final String NEW_NAME_KEY = "newName";
  public static final String ACTOR_USER_ID_KEY = "actorUserId";
  public static final String TIMESTAMP_KEY = "timestamp";

  @Schema(description = "Identifier of the action.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Type of the action.", readOnly = true)
  @JsonProperty(TYPE_KEY)
  private final @NotNull ResourceActionTypeDto type;

  @Schema(description = "Identifier of the resource this action targets.", readOnly = true)
  @JsonProperty(RESOURCE_ID_KEY)
  private final @NotNull String resourceId;

  @Schema(
      description = "Identifier of the parent of the resource before the action.",
      readOnly = true)
  @JsonProperty(OLD_PARENT_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  private final String oldParentId;

  @Schema(description = "Name of the resource before the action.", readOnly = true)
  @JsonProperty(OLD_NAME_KEY)
  @JsonInclude(Include.NON_NULL)
  private final String oldName;

  @Schema(
      description = "Identifier of the parent of the resource after the action.",
      readOnly = true)
  @JsonProperty(NEW_PARENT_ID_KEY)
  @JsonInclude(Include.NON_NULL)
  private final String newParentId;

  @Schema(description = "Name of the resource after the action.", readOnly = true)
  @JsonProperty(NEW_NAME_KEY)
  @JsonInclude(Include.NON_NULL)
  private final String newName;

  @Schema(description = "User identifier of the actor that initiated the action.", readOnly = true)
  @JsonProperty(ACTOR_USER_ID_KEY)
  private final @NotNull String actorUserId;

  @Schema(description = "Timestamp that the action occurred at.", readOnly = true)
  @JsonProperty(TIMESTAMP_KEY)
  private final @NotNull Instant timestamp;

  private ResourceActionDto(@Nonnull Builder builder) {
    id = builder.id;
    type = builder.type;
    resourceId = builder.resourceId;
    oldParentId = builder.oldParentId;
    oldName = builder.oldName;
    newParentId = builder.newParentId;
    newName = builder.newName;
    actorUserId = builder.actorUserId;
    timestamp = builder.timestamp;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull String resourceId() {
    return resourceId;
  }

  public @Nonnull ResourceActionTypeDto type() {
    return type;
  }

  public @Nullable String oldParent() {
    return oldParentId;
  }

  public @Nullable String oldName() {
    return oldName;
  }

  public @Nullable String newParent() {
    return newParentId;
  }

  public @Nullable String newName() {
    return newName;
  }

  public @Nonnull String actorUserId() {
    return actorUserId;
  }

  public @Nonnull Instant timestamp() {
    return timestamp;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id, type, resourceId, oldParentId, oldName, newParentId, newName, actorUserId, timestamp);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceActionDto that)) {
      return false;
    }
    return Objects.equals(id, that.id)
        && type == that.type
        && Objects.equals(resourceId, that.resourceId)
        && Objects.equals(oldParentId, that.oldParentId)
        && Objects.equals(oldName, that.oldName)
        && Objects.equals(newParentId, that.newParentId)
        && Objects.equals(newName, that.newName)
        && Objects.equals(actorUserId, that.actorUserId)
        && Objects.equals(timestamp, that.timestamp);
  }

  public static final class Builder {

    private String id;
    private ResourceActionTypeDto type;
    private String resourceId;
    private String oldParentId;
    private String oldName;
    private String newParentId;
    private String newName;
    private String actorUserId;
    private Instant timestamp;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder type(@Nonnull ResourceActionTypeDto type) {
      this.type = type;
      return this;
    }

    public Builder resourceId(@Nonnull String resourceId) {
      this.resourceId = resourceId;
      return this;
    }

    public Builder oldParentId(@Nullable String oldParentId) {
      this.oldParentId = oldParentId;
      return this;
    }

    public Builder oldName(@Nullable String oldName) {
      this.oldName = oldName;
      return this;
    }

    public Builder newParentId(@Nullable String newParentId) {
      this.newParentId = newParentId;
      return this;
    }

    public Builder newName(@Nullable String newName) {
      this.newName = newName;
      return this;
    }

    public Builder actorUserId(@Nonnull String actorUserId) {
      this.actorUserId = actorUserId;
      return this;
    }

    public Builder timestamp(@Nonnull Instant timestamp) {
      this.timestamp = timestamp;
      return this;
    }

    public @Nonnull ResourceActionDto build() {
      return new ResourceActionDto(this);
    }
  }
}
