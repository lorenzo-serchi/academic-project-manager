/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamStatus;

public record TeamEntityDto(
    // non-optional fields
    long id,
    @Nonnull TeamIdExt teamId,
    @Nonnull UserEntityDto leader,
    @Nonnull Integer membersCount,
    @Nonnull TeamStatus status,
    @Nullable Instant verifiedAt,
    @Nonnull Boolean discoverable,
    @Nonnull Instant createdAt,
    @Nonnull Instant lastActiveAt,
    // optional fields
    @Nullable Boolean publishingConsent,
    @Nullable SpaceIdExt spaceId,
    @Nullable SpaceName spaceName,
    @Nullable CursoredPage<TeamMemberEntityDto> members,
    @Nullable AssignmentEntityDto assignment)
    implements EntityDto {

  private TeamEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.teamId,
        builder.leader,
        builder.membersCount,
        builder.status,
        builder.verifiedAt,
        builder.discoverable,
        builder.createdAt,
        builder.lastActiveAt,
        builder.publishingConsent,
        builder.spaceId,
        builder.spaceName,
        builder.members,
        builder.assignment);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private TeamIdExt teamId;
    private UserEntityDto leader;
    private Integer membersCount;
    private TeamStatus status;
    private Instant verifiedAt;
    private Boolean discoverable;
    private Instant createdAt;
    private Instant lastActiveAt;
    private Boolean publishingConsent;
    private SpaceIdExt spaceId;
    private SpaceName spaceName;
    private CursoredPage<TeamMemberEntityDto> members;
    private AssignmentEntityDto assignment;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder teamId(@Nonnull TeamIdExt teamId) {
      this.teamId = teamId;
      return this;
    }

    public Builder leader(@Nonnull UserEntityDto leader) {
      this.leader = leader;
      return this;
    }

    public Builder membersCount(int membersCount) {
      this.membersCount = membersCount;
      return this;
    }

    public Builder status(@Nonnull TeamStatus status) {
      this.status = status;
      return this;
    }

    public Builder verifiedAt(@Nullable Instant verifiedAt) {
      this.verifiedAt = verifiedAt;
      return this;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder lastActiveAt(@Nonnull Instant lastActiveAt) {
      this.lastActiveAt = lastActiveAt;
      return this;
    }

    public Builder publishingConsent(@Nullable Boolean publishingConsent) {
      this.publishingConsent = publishingConsent;
      return this;
    }

    public Builder spaceId(@Nullable SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder spaceName(@Nullable SpaceName spaceName) {
      this.spaceName = spaceName;
      return this;
    }

    public Builder members(@Nullable CursoredPage<TeamMemberEntityDto> members) {
      this.members = members;
      return this;
    }

    public Builder assignment(@Nullable AssignmentEntityDto assignment) {
      this.assignment = assignment;
      return this;
    }

    public TeamEntityDto build() {
      return new TeamEntityDto(this);
    }
  }
}
