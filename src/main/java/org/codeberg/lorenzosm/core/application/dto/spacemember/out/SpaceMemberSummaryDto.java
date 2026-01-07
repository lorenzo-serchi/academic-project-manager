/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.spacemember.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceRoleDto;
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
  private final @NotNull UserSummaryDto user;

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

  public @Nonnull UserSummaryDto getUser() {
    return user;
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

    public Builder user(@Nonnull UserSummaryDto user) {
      this.user = user;
      return this;
    }

    public SpaceMemberSummaryDto build() {
      return new SpaceMemberSummaryDto(this);
    }
  }
}
