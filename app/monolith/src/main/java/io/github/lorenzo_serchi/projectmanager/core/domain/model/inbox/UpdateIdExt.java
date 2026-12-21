/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.EntityIdExt;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.InvalidEntityIdException;

@Embeddable
public class UpdateIdExt implements EntityIdExt {

  @Column(name = "update_id_ext", unique = true, nullable = false, updatable = false)
  private @NotNull UUID id;

  protected UpdateIdExt() {}

  private UpdateIdExt(@Nonnull UUID id) {
    this.id = id;
  }

  public static @Nonnull UpdateIdExt of(@Nonnull String uuidString) {
    final UUID uuid;
    try {
      uuid = UUID.fromString(uuidString);
    } catch (IllegalArgumentException e) {
      throw new InvalidEntityIdException();
    }
    return new UpdateIdExt(uuid);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof UpdateIdExt updateId)) return false;
    return Objects.equals(id, updateId.id);
  }

  @Override
  public String toString() {
    return id.toString();
  }
}
