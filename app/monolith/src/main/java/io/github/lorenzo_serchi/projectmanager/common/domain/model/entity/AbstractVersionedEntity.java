/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import java.util.Objects;

/** Represents a versioned entity. */
@MappedSuperclass
public abstract class AbstractVersionedEntity<I> implements BaseEntity<I> {

  @Version private Integer version;

  @Override
  public int hashCode() {
    return Objects.hashCode(version);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AbstractVersionedEntity<?> that)) return false;
    return Objects.equals(version, that.version);
  }
}
