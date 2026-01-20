/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;
import org.codeberg.lorenzosm.common.domain.model.EntityId;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;

@Embeddable
public class UpdateId implements EntityId {

  @Column(name = "update_id_ext", unique = true, nullable = false, updatable = false)
  private @NotNull UUID id;

  protected UpdateId() {}

  private UpdateId(@Nonnull UUID id) {
    this.id = id;
  }

  public static @Nonnull UpdateId of(@Nonnull String uuidString) {
    final UUID uuid;
    try {
      uuid = UUID.fromString(uuidString);
    } catch (IllegalArgumentException e) {
      throw new InvalidEntityIdException();
    }
    return new UpdateId(uuid);
  }

  @Override
  public @Nonnull String asString() {
    return id.toString();
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof UpdateId updateId)) return false;
    return Objects.equals(id, updateId.id);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }
}
