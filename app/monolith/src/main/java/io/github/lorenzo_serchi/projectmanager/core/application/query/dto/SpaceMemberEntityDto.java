/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;

public record SpaceMemberEntityDto(
    // non-optional fields
    long id,
    @Nonnull SpaceMemberIdExt spaceMemberId,
    @Nonnull SpaceRole role,
    @Nonnull Instant joinedAt,
    @Nonnull SpaceMemberStatus status,
    @Nullable Instant leftAt,
    @Nullable Integer activeAdvisoriesLimit,
    @Nullable Integer activeAdvisoriesCount,
    // optional fields
    @Nullable UserEntityDto user,
    @Nullable SpaceIdExt spaceId,
    @Nullable SpaceMemberAbout about)
    implements EntityDto {

  private SpaceMemberEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.spaceMemberId,
        builder.role,
        builder.joinedAt,
        builder.status,
        builder.leftAt,
        builder.activeAdvisoriesLimit,
        builder.activeAdvisoriesCount,
        builder.user,
        builder.spaceId,
        builder.about);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private SpaceMemberIdExt spaceMemberId;
    private SpaceRole role;
    private Instant joinedAt;
    private SpaceMemberStatus status;
    private Instant leftAt;
    private Integer activeAdvisoriesLimit;
    private Integer activeAdvisoriesCount;
    private UserEntityDto user;
    private SpaceIdExt spaceId;
    private SpaceMemberAbout about;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder spaceMemberId(@Nonnull SpaceMemberIdExt spaceMemberId) {
      this.spaceMemberId = spaceMemberId;
      return this;
    }

    public Builder role(@Nonnull SpaceRole role) {
      this.role = role;
      return this;
    }

    public Builder status(@Nonnull SpaceMemberStatus status) {
      this.status = status;
      return this;
    }

    public Builder joinedAt(@Nonnull Instant joinedAt) {
      this.joinedAt = joinedAt;
      return this;
    }

    public Builder leftAt(@Nullable Instant leftAt) {
      this.leftAt = leftAt;
      return this;
    }

    public Builder activeAdvisoriesLimit(@Nullable Integer activeAdvisoriesLimit) {
      this.activeAdvisoriesLimit = activeAdvisoriesLimit;
      return this;
    }

    public Builder activeAdvisoriesCount(@Nullable Integer activeAdvisoriesCount) {
      this.activeAdvisoriesCount = activeAdvisoriesCount;
      return this;
    }

    public Builder user(@Nullable UserEntityDto user) {
      this.user = user;
      return this;
    }

    public Builder spaceId(@Nullable SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder about(@Nullable SpaceMemberAbout about) {
      this.about = about;
      return this;
    }

    public @Nonnull SpaceMemberEntityDto build() {
      return new SpaceMemberEntityDto(this);
    }
  }
}
