/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.spacemember.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceMemberSummary",
    description = "Essential information of a space member (read-only).")
@JsonDeserialize(builder = SpaceMemberSummaryDto.Builder.class)
public class SpaceMemberSummaryDto implements ApplicationDto {

  @Schema(description = "Identifier of the space member.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Role of the space member.", readOnly = true)
  private final @NotNull SpaceRoleDto role;

  @Schema(description = "Summary user information of the space member.", readOnly = true)
  private final UserSummaryDto user;

  private SpaceMemberSummaryDto(Builder builder) {
    id = builder.id;
    role = builder.role;
    user = builder.user;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull SpaceRoleDto getRole() {
    return role;
  }

  public @Nullable UserSummaryDto getUser() {
    return user;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpaceMemberSummaryDto that)) return false;
    return Objects.equals(id, that.id) && role == that.role && Objects.equals(user, that.user);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, role, user);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private SpaceRoleDto role;
    private UserSummaryDto user;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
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

    public SpaceMemberSummaryDto build() {
      return new SpaceMemberSummaryDto(this);
    }
  }
}
