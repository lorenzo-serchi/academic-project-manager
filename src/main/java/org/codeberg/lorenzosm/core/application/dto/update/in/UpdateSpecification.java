/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface UpdateSpecification extends LeafSpecification<Update> {

  static @Nonnull ByUser userHasId(@Nonnull UserId userId) {
    return new ByUser(userId);
  }

  static @Nonnull BySeen updateSeenStatusIs(boolean value) {
    return new BySeen(value);
  }

  static @Nonnull ByUpdateType typeOfTheUpdateIs(@Nonnull UpdateType type) {
    return new ByUpdateType(type);
  }

  static @Nonnull ByCreatedAfterOrAt updateIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore updateIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  record ByUser(@Nonnull UserId userId) implements UpdateSpecification {}

  record BySeen(boolean value) implements UpdateSpecification {}

  record ByUpdateType(@Nonnull UpdateType type) implements UpdateSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements UpdateSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements UpdateSpecification {}
}
