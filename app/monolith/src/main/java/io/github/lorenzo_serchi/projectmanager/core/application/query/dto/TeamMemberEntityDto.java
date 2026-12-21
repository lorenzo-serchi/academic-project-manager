/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;

public record TeamMemberEntityDto(
    // non-optional fields
    long id,
    @Nonnull TeamMemberIdExt teamMemberId,
    @Nonnull UserEntityDto user,
    @Nonnull Boolean leader,
    @Nonnull Boolean publishingConsent,
    @Nonnull Instant createdAt,
    // optional fields
    @Nullable TeamIdExt teamId)
    implements EntityDto {

  private TeamMemberEntityDto(Builder builder) {
    this(
        builder.id,
        builder.teamMemberId,
        builder.user,
        builder.leader,
        builder.publishingConsent,
        builder.createdAt,
        builder.teamId);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private TeamMemberIdExt teamMemberId;
    private UserEntityDto user;
    private Boolean leader;
    private Boolean publishingConsent;
    private Instant createdAt;
    private TeamIdExt teamId;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder teamMemberId(@Nonnull TeamMemberIdExt teamMemberId) {
      this.teamMemberId = teamMemberId;
      return this;
    }

    public Builder user(@Nonnull UserEntityDto user) {
      this.user = user;
      return this;
    }

    public Builder leader(boolean leader) {
      this.leader = leader;
      return this;
    }

    public Builder publishingConsent(boolean publishingConsent) {
      this.publishingConsent = publishingConsent;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder teamId(@Nullable TeamIdExt teamId) {
      this.teamId = teamId;
      return this;
    }

    public TeamMemberEntityDto build() {
      return new TeamMemberEntityDto(this);
    }
  }
}
