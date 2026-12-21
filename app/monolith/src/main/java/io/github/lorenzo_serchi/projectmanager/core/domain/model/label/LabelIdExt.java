/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.label;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.EntityIdExt;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.InvalidEntityIdException;

@Embeddable
public class LabelIdExt implements EntityIdExt {

  @Column(name = "label_id_ext", unique = true, nullable = false, updatable = false)
  private @NotNull UUID id;

  protected LabelIdExt() {}

  private LabelIdExt(@Nonnull UUID id) {
    this.id = Objects.requireNonNull(id);
  }

  /**
   * @param uuidString string representation of a UUID.
   * @throws InvalidEntityIdException if the {@code uuidString} is not a valid UUID.
   */
  public static LabelIdExt of(@Nonnull String uuidString) {
    final UUID uuid;
    try {
      uuid = UUID.fromString(uuidString);
    } catch (IllegalArgumentException e) {
      throw new InvalidEntityIdException();
    }
    return new LabelIdExt(uuid);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof LabelIdExt labelId)) {
      return false;
    }
    return Objects.equals(id, labelId.id);
  }

  @Override
  public String toString() {
    return id.toString();
  }
}
