/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.progressreview;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;
import org.codeberg.lorenzosm.common.domain.model.EntityId;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;

@Embeddable
public class AssignmentProgressReviewId implements EntityId {

  @Column(
      name = "assignment_progress_review_id_ext",
      unique = true,
      nullable = false,
      updatable = false)
  private @NotNull UUID id;

  protected AssignmentProgressReviewId() {}

  private AssignmentProgressReviewId(@Nonnull UUID id) {
    this.id = Objects.requireNonNull(id);
  }

  public static AssignmentProgressReviewId of(@Nonnull String uuidString) {
    final UUID uuid;
    try {
      uuid = UUID.fromString(uuidString);
    } catch (IllegalArgumentException e) {
      throw new InvalidEntityIdException();
    }
    return new AssignmentProgressReviewId(uuid);
  }

  @Override
  public @Nonnull String asString() {
    return id.toString();
  }
}
