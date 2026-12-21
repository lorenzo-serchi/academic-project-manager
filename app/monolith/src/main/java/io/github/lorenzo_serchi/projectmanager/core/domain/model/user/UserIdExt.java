/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.EntityIdExt;

@Embeddable
public class UserIdExt implements EntityIdExt {

  /*
   * FIXME [performance] although this is derived from Keycloak (opaque), it would be (slightly)
   * more efficient to store as a UUID instead (if a shape guarantee can be made).
   *
   * If possible, it would also improve performance to configure Keycloak to use UUID v7s or some
   * other identifier that does not fragment indexes.
   *
   * A small improvement here would result in a large overall application performance increase,
   * since a lot of use-cases rely on user identifiers (especially for denormalization).
   */
  @Column(name = "user_id_ext", unique = true, nullable = false, updatable = false)
  private @NotBlank String id;

  protected UserIdExt() {}

  private UserIdExt(@Nonnull String id) {
    this.id = Objects.requireNonNull(id);
  }

  public static @Nonnull UserIdExt of(@Nonnull String id) {
    return new UserIdExt(id);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof UserIdExt userId)) {
      return false;
    }
    return Objects.equals(id, userId.id);
  }

  @Override
  public String toString() {
    return id;
  }
}
