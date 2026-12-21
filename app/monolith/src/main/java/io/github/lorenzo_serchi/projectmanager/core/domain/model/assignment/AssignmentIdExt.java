/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.EntityIdExt;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.InvalidEntityIdException;

@Embeddable
public class AssignmentIdExt implements EntityIdExt {

  @Column(name = "assignment_id_ext", unique = true, nullable = false, updatable = false)
  private @NotNull UUID id;

  protected AssignmentIdExt() {}

  private AssignmentIdExt(@Nonnull UUID id) {
    this.id = Objects.requireNonNull(id);
  }

  public static AssignmentIdExt of(@Nonnull String uuidString) {
    final UUID uuid;
    try {
      uuid = UUID.fromString(uuidString);
    } catch (IllegalArgumentException e) {
      throw new InvalidEntityIdException();
    }
    return new AssignmentIdExt(uuid);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentIdExt that)) {
      return false;
    }
    return Objects.equals(id, that.id);
  }

  @Override
  public String toString() {
    return id.toString();
  }
}
