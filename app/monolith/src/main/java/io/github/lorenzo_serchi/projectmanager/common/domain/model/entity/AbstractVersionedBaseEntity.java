/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import java.util.Objects;

/** Represents a versioned entity with identifier. */
@MappedSuperclass
public class AbstractVersionedBaseEntity extends AbstractBaseEntity {

  @Version private Integer version;

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), version);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AbstractVersionedBaseEntity that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(version, that.version);
  }
}
