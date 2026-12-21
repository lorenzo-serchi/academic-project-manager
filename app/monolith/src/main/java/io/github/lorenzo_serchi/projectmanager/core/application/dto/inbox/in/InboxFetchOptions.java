/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Set;

public record InboxFetchOptions(@Nonnull Set<InboxFetchOptionalField> fieldsToInclude) {

  private InboxFetchOptions(@Nonnull Builder builder) {
    this(Set.copyOf(builder.fieldsToInclude));
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {
    private Set<InboxFetchOptionalField> fieldsToInclude = new HashSet<>();

    private Builder() {}

    public Builder fieldsToInclude(@Nonnull Set<InboxFetchOptionalField> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return this;
    }

    public @Nonnull InboxFetchOptions build() {
      return new InboxFetchOptions(this);
    }
  }
}
