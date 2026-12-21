/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class UserFetchOptions {
  private final Set<UserFetchOptionalField> fieldsToInclude;
  private final UserIdExt requesterUserId;

  private UserFetchOptions(@Nonnull Builder builder) {
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    requesterUserId = builder.requesterUserId;
  }

  public static @Nonnull UserFetchOptions ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull Set<UserFetchOptionalField> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nullable UserIdExt requesterUserId() {
    return requesterUserId;
  }

  public static final class Builder {
    private Set<UserFetchOptionalField> fieldsToInclude = new HashSet<>();
    private UserIdExt requesterUserId;

    private Builder() {}

    public Builder fieldsToInclude(@Nonnull Set<UserFetchOptionalField> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return this;
    }

    public Builder requesterUserId(@Nullable UserIdExt requesterUserId) {
      this.requesterUserId = requesterUserId;
      return this;
    }

    public @Nonnull UserFetchOptions build() {
      return new UserFetchOptions(this);
    }
  }
}
