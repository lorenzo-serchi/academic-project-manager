/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;
import org.codeberg.lorenzosm.common.domain.model.EntityId;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;

@Embeddable
public class SpaceId implements EntityId {

  @Column(name = "space_id_ext", unique = true, nullable = false, updatable = false)
  private @NotNull UUID id;

  protected SpaceId() {}

  private SpaceId(@Nonnull UUID id) {
    this.id = Objects.requireNonNull(id);
  }

  /**
   * @param uuidString string representation of a UUID.
   * @throws InvalidEntityIdException if the {@code uuidString} is not a valid UUID.
   */
  public static @Nonnull SpaceId of(@Nonnull String uuidString) {
    final UUID uuid;
    try {
      uuid = UUID.fromString(uuidString);
    } catch (IllegalArgumentException e) {
      throw new InvalidEntityIdException();
    }
    return new SpaceId(uuid);
  }

  @Override
  public @Nonnull String asString() {
    return id.toString();
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpaceId spaceId)) {
      return false;
    }
    return Objects.equals(id, spaceId.id);
  }
}
