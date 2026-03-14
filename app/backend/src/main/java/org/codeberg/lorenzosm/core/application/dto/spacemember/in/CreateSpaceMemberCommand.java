/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.spacemember.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public class CreateSpaceMemberCommand {

  private final SpaceId spaceId;
  private final UserId userId;
  private final SpaceRole role;
  private final Integer maxAdvisableTasks;
  private final String password;

  private CreateSpaceMemberCommand(Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    userId = Objects.requireNonNull(builder.userId);
    role = Objects.requireNonNull(builder.role);
    maxAdvisableTasks = builder.maxAdvisableTasks;
    password = Objects.requireNonNull(builder.password);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }

  public @Nonnull UserId userId() {
    return userId;
  }

  public @Nonnull SpaceRole role() {
    return role;
  }

  public @Nullable Integer maxAdvisableTasks() {
    return maxAdvisableTasks;
  }

  public @Nonnull String password() {
    return password;
  }

  public static final class Builder {

    private SpaceId spaceId;
    private UserId userId;
    private SpaceRole role;
    private Integer maxAdvisableTasks;
    private String password;

    private Builder() {}

    public Builder spaceId(@Nonnull SpaceId spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder userId(@Nonnull UserId userId) {
      this.userId = userId;
      return this;
    }

    public Builder role(@Nonnull SpaceRole role) {
      this.role = role;
      return this;
    }

    public Builder maxAdvisableTasks(@Nullable Integer maxAdvisableTasks) {
      this.maxAdvisableTasks = maxAdvisableTasks;
      return this;
    }

    public Builder password(@Nonnull String password) {
      this.password = password;
      return this;
    }

    public CreateSpaceMemberCommand build() {
      return new CreateSpaceMemberCommand(this);
    }
  }
}
