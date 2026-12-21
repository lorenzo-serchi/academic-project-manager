/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class SpaceFetchOptions {
  private final Set<SpaceFetchOptionalField> fieldsToInclude;
  private final UserIdExt requesterUserId;

  private SpaceFetchOptions(@Nonnull Builder builder) {
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    requesterUserId = builder.requesterUserId;
  }

  public static @Nonnull SpaceFetchOptions ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static @Nonnull Builder newBuilder(@Nonnull SpaceFetchOptions other) {
    final var builder = new Builder();
    builder.fieldsToInclude = Set.copyOf(other.fieldsToInclude);
    builder.requesterUserId = other.requesterUserId;
    return builder;
  }

  public @Nonnull Set<SpaceFetchOptionalField> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nullable UserIdExt requesterUserId() {
    return requesterUserId;
  }

  public static final class Builder {
    private Set<SpaceFetchOptionalField> fieldsToInclude = new HashSet<>();
    private UserIdExt requesterUserId;

    private Builder() {}

    public Builder fieldsToInclude(@Nonnull Set<SpaceFetchOptionalField> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return this;
    }

    public Builder requesterUserId(@Nullable UserIdExt requesterUserId) {
      this.requesterUserId = requesterUserId;
      return this;
    }

    public @Nonnull SpaceFetchOptions build() {
      return new SpaceFetchOptions(this);
    }
  }
}
