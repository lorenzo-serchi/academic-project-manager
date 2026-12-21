/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.EntityIdExt;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.InvalidEntityIdException;

@Embeddable
public class ResourceCommentIdExt implements EntityIdExt {

  @Column(name = "comment_id_ext", unique = true, nullable = false, updatable = false)
  private @NotNull UUID id;

  protected ResourceCommentIdExt() {}

  private ResourceCommentIdExt(@Nonnull UUID id) {
    this.id = Objects.requireNonNull(id);
  }

  /**
   * @param uuidString string representation of a UUID.
   * @throws InvalidEntityIdException if the {@code uuidString} is not a valid UUID.
   */
  public static @Nonnull ResourceCommentIdExt of(@Nonnull String uuidString) {
    final UUID uuid;
    try {
      uuid = UUID.fromString(uuidString);
    } catch (IllegalArgumentException e) {
      throw new InvalidEntityIdException();
    }
    return new ResourceCommentIdExt(uuid);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceCommentIdExt that)) {
      return false;
    }
    return Objects.equals(id, that.id);
  }

  @Override
  public String toString() {
    return id.toString();
  }
}
