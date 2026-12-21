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
import jakarta.persistence.SequenceGenerator;
import java.util.Objects;

/**
 * Base Entity used during testing. Unlike the production entity, this uses a generated sequence
 * allocation size of 1. The goal is to be able to count queries more predictably (at the cost of
 * performance). Useful for N+1 integration tests.
 */
@MappedSuperclass
public abstract class AbstractBaseEntity implements BaseEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "test_seq")
  @SequenceGenerator(name = "test_seq", allocationSize = 1)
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
