/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class RequestFetchOptions {
  private final Set<RequestFetchOptionalField> fieldsToInclude;
  private final UserIdExt requesterUserId;

  private RequestFetchOptions(@Nonnull Builder builder) {
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    requesterUserId = builder.requesterUserId;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static @Nonnull RequestFetchOptions ofDefault() {
    return newBuilder().build();
  }

  public @Nonnull Set<RequestFetchOptionalField> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nullable UserIdExt requesterUserId() {
    return requesterUserId;
  }

  public static final class Builder {
    private Set<RequestFetchOptionalField> fieldsToInclude = new HashSet<>();
    private UserIdExt requesterUserId;

    private Builder() {}

    public Builder fieldsToInclude(@Nonnull Set<RequestFetchOptionalField> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return this;
    }

    public Builder requesterUserId(@Nullable UserIdExt requesterUserId) {
      this.requesterUserId = requesterUserId;
      return this;
    }

    public RequestFetchOptions build() {
      return new RequestFetchOptions(this);
    }
  }
}
