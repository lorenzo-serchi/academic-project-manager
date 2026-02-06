/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import java.util.Objects;
import org.codeberg.lorenzosm.common.domain.model.EntityId;

@Embeddable
public class UserId implements EntityId {

  /*
   * FIXME: [performance] although this is derived from Keycloak (opaque), it would be (slightly)
   * more efficient to store as a UUID instead (if a shape guarantee can be made).
   *
   * If possible, it would also improve performance to configure Keycloak to use UUID v7s or some
   * other identifier that does not fragment indexes.
   *
   * An small improvement here would result in a large overall application performance increase,
   * since a lot of use-cases rely on user identifiers (especially for denormalization).
   */
  @Column(name = "user_id_ext")
  private @NotBlank String id;

  protected UserId() {}

  private UserId(@Nonnull String id) {
    this.id = Objects.requireNonNull(id);
  }

  public static @Nonnull UserId of(@Nonnull String id) {
    return new UserId(id);
  }

  @Override
  public @Nonnull String asString() {
    return id;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof UserId userId)) {
      return false;
    }
    return Objects.equals(id, userId.id);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }
}
