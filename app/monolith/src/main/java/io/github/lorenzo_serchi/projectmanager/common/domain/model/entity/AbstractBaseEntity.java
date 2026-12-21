/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.util.Objects;

@MappedSuperclass
public abstract class AbstractBaseEntity implements BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE)
  private Long id;

  protected AbstractBaseEntity() {}

  /** The identifier is null at creation, before it is first persisted to the data store. */
  @Override
  public @Nullable Long getId() {
    return id;
  }

  /**
   * Get the entity identifier.
   *
   * @throws NullPointerException if the identifier is not yet set
   * @see #getId()
   */
  @Override
  public @Nonnull Long getIdNonNull() {
    return Objects.requireNonNull(id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AbstractBaseEntity that)) return false;
    return Objects.equals(id, that.id);
  }
}
