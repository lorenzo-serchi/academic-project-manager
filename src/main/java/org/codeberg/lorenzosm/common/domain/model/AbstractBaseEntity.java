/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model;

import static jakarta.persistence.GenerationType.SEQUENCE;

import jakarta.annotation.Nullable;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.util.Objects;

@MappedSuperclass
public abstract class AbstractBaseEntity implements BaseEntity {

  @Id
  @GeneratedValue(strategy = SEQUENCE)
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
