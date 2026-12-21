/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;

public final class FaqCreated extends FaqEvent {

  final boolean drafted;
  final SpaceIdExt spaceId;
  final SpaceName spaceName;

  FaqCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull FaqIdExt aggregateId,
      boolean drafted,
      @Nonnull SpaceIdExt spaceId,
      @Nonnull SpaceName spaceName) {
    super(id, timestamp, aggregateId);
    this.drafted = drafted;
    this.spaceId = Objects.requireNonNull(spaceId);
    this.spaceName = Objects.requireNonNull(spaceName);
  }

  public boolean drafted() {
    return drafted;
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
  }
}
