/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model;

import jakarta.annotation.Nullable;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.SequenceGenerator;
import java.util.Objects;

/**
 * Base Entity used during testing. Unlike the production entity, this uses a generated sequence
 * allocation size of 1. The goal is to be able to count queries more predictably (at the cost
 * of performance). Useful for N+1 integration tests.
 */
@MappedSuperclass
public abstract class AbstractBaseEntity implements BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "testing_seq")
  @SequenceGenerator(name = "testing_seq", allocationSize = 1)
  private Long id;

  protected AbstractBaseEntity() {}

  public @Nullable Long id() {
    return id;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AbstractBaseEntity that)) {
      return false;
    }
    return Objects.equals(id, that.id);
  }
}
