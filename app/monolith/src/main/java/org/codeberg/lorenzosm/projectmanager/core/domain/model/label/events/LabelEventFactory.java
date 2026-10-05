/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.label.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.DomainEventFactory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;

public final class LabelEventFactory extends DomainEventFactory {

  private LabelEventFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull LabelCreated labelCreated(
      @Nonnull Label label, @Nonnull Instant timestamp) {
    return new LabelCreated(randomId(), timestamp, label.getLabelId());
  }

  public static @Nonnull LabelTombstoned labelTombstoned(
      @Nonnull Label label, @Nonnull Instant timestamp) {
    return new LabelTombstoned(randomId(), timestamp, label.getLabelId());
  }
}
