/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.spacemember.out;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SpaceMember", description = "A member of a space.")
@JsonDeserialize(builder = SpaceMemberDto.Builder.class)
public class SpaceMemberDto implements ApplicationDto {

  @Schema(description = "Identifier of the space member.", readOnly = true)
  private final @NotNull String id;

  @Schema(
      description = "Identifier of the space that the space member belongs to.",
      readOnly = true)
  private final @NotNull String spaceId;

  @Schema(description = "Role of the space member.", readOnly = true)
  private final @NotNull SpaceRoleDto role;

  @Schema(description = "User information of the space member.", readOnly = true)
  private final @NotNull UserSummaryDto user;

  @Schema(
      description =
          "Information about the interests and prospects of the user within the context of a space.")
  private final String about;

  @Schema(description = "Maximum advisable tasks of the space member.")
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @PositiveOrZero(message = "{space_member.dto.max_advisable_tasks.positive_or_zero}")
  private final Integer maxAdvisableTasks;

  @Schema(description = "Actively advised tasks count of the space member.")
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @PositiveOrZero(message = "{space_member.dto.actively_advised_tasks_count.positive_or_zero}")
  private final Integer activelyAdvisedTasksCount;

  @Schema(description = "Date when the space member joined the space.", readOnly = true)
  private final @NotNull Instant joinedAt;

  private SpaceMemberDto(Builder builder) {
    id = builder.id;
    spaceId = builder.spaceId;
    role = builder.role;
    user = builder.user;
    about = builder.about;
    maxAdvisableTasks = builder.maxAdvisableTasks;
    activelyAdvisedTasksCount = builder.activelyAdvisedTasksCount;
    joinedAt = builder.joinedAt;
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

  public @Nonnull SpaceRoleDto getRole() {
    return role;
  }

  public @Nullable UserSummaryDto getUser() {
    return user;
  }

  public @Nullable String getAbout() {
    return about;
  }

  public @Nullable Integer getMaxAdvisableTasks() {
    return maxAdvisableTasks;
  }

  public @Nullable Integer getActivelyAdvisedTasksCount() {
    return activelyAdvisedTasksCount;
  }

  public @Nonnull Instant getJoinedAt() {
    return joinedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpaceMemberDto that)) return false;
    return Objects.equals(id, that.id)
        && Objects.equals(spaceId, that.spaceId)
        && role == that.role
        && Objects.equals(user, that.user)
        && Objects.equals(about, that.about)
        && Objects.equals(maxAdvisableTasks, that.maxAdvisableTasks)
        && Objects.equals(activelyAdvisedTasksCount, that.activelyAdvisedTasksCount)
        && Objects.equals(joinedAt, that.joinedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id, spaceId, role, user, about, maxAdvisableTasks, activelyAdvisedTasksCount, joinedAt);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String spaceId;
    private SpaceRoleDto role;
    private UserSummaryDto user;
    private String about;
    private Integer maxAdvisableTasks;
    private Integer activelyAdvisedTasksCount;
    private Instant joinedAt;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder role(@Nonnull SpaceRoleDto role) {
      this.role = role;
      return this;
    }

    public Builder user(@Nullable UserSummaryDto user) {
      this.user = user;
      return this;
    }

    public Builder about(@Nullable String about) {
      this.about = about;
      return this;
    }

    public Builder maxAdvisableTasks(@Nullable Integer maxAdvisableTasks) {
      this.maxAdvisableTasks = maxAdvisableTasks;
      return this;
    }

    public Builder activelyAdvisedTasksCount(@Nullable Integer activelyAdvisedTasksCount) {
      this.activelyAdvisedTasksCount = activelyAdvisedTasksCount;
      return this;
    }

    public Builder joinedAt(@Nonnull Instant joinedAt) {
      this.joinedAt = joinedAt;
      return this;
    }

    public SpaceMemberDto build() {
      return new SpaceMemberDto(this);
    }
  }
}
