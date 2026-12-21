/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public record InboxFetchQuery(@Nonnull UserIdExt userId, @Nonnull InboxFetchOptions fetchOptions) {

  private InboxFetchQuery(@Nonnull Builder builder) {
    this(Objects.requireNonNull(builder.userId), Objects.requireNonNull(builder.fetchOptions));
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private UserIdExt userId;
    private InboxFetchOptions fetchOptions;

    private Builder() {}

    public Builder userId(@Nonnull UserIdExt userId) {
      this.userId = userId;
      return this;
    }

    public Builder fetchOptions(@Nonnull InboxFetchOptions fetchOptions) {
      this.fetchOptions = fetchOptions;
      return this;
    }

    public InboxFetchQuery build() {
      return new InboxFetchQuery(this);
    }
  }
}
