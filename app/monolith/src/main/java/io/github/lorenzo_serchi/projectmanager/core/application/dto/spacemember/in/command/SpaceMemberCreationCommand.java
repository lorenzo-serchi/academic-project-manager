/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public class SpaceMemberCreationCommand {

  private final SpaceIdExt spaceId;
  private final UserIdExt userId;
  private final SpaceRole role;
  private final Integer activeAdvisoriesLimit;
  private final String password;

  private SpaceMemberCreationCommand(Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    userId = Objects.requireNonNull(builder.userId);
    role = Objects.requireNonNull(builder.role);
    activeAdvisoriesLimit = builder.activeAdvisoriesLimit;
    password = Objects.requireNonNull(builder.password);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull UserIdExt userId() {
    return userId;
  }

  public @Nonnull SpaceRole role() {
    return role;
  }

  public int activeAdvisoriesLimit() {
    return activeAdvisoriesLimit;
  }

  public @Nonnull String password() {
    return password;
  }

  public static final class Builder {

    private SpaceIdExt spaceId;
    private UserIdExt userId;
    private SpaceRole role;
    private int activeAdvisoriesLimit;
    private String password;

    private Builder() {}

    public Builder spaceId(@Nonnull SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder userId(@Nonnull UserIdExt userId) {
      this.userId = userId;
      return this;
    }

    public Builder role(@Nonnull SpaceRole role) {
      this.role = role;
      return this;
    }

    public Builder activeAdvisoriesLimit(int activeAdvisoriesLimit) {
      this.activeAdvisoriesLimit = activeAdvisoriesLimit;
      return this;
    }

    public Builder password(@Nonnull String password) {
      this.password = password;
      return this;
    }

    public SpaceMemberCreationCommand build() {
      return new SpaceMemberCreationCommand(this);
    }
  }
}
