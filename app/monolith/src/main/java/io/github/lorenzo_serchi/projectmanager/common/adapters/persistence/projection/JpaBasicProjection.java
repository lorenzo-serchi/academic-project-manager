/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection;

import jakarta.annotation.Nonnull;

public final class JpaBasicProjection extends JpaAbstractBaseProjection {

  private <B extends Builder<B>> JpaBasicProjection(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public static class Builder<B extends Builder<B>> extends JpaAbstractBaseProjection.Builder<B> {

    public @Nonnull JpaBasicProjection build() {
      return new JpaBasicProjection(this);
    }
  }
}
