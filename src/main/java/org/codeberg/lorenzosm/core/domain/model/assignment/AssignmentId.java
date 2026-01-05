/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;
import org.codeberg.lorenzosm.common.domain.model.EntityId;

@Embeddable
public class AssignmentId implements EntityId {

  @Column(name = "assignment_id_ext", unique = true, nullable = false, updatable = false)
  private @NotNull UUID id;

  protected AssignmentId() {}

  private AssignmentId(@Nonnull UUID id) {
    this.id = Objects.requireNonNull(id);
  }

  public static AssignmentId of(@Nonnull String id) {
    return new AssignmentId(UUID.fromString(id));
  }

  @Override
  public @Nonnull String asString() {
    return id.toString();
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentId that)) {
      return false;
    }
    return Objects.equals(id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }
}
