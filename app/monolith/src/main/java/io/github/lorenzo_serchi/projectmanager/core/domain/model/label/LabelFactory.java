/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.label;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;

public final class LabelFactory extends DomainModelFactory {

  private LabelFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull Label.Builder newLabelBuilder(
      @Nonnull Space space,
      @Nonnull LabelName name,
      @Nonnull LabelDescription description,
      @Nonnull Instant now) {
    return Label.newBuilder(LabelIdExt.of(randomId()), space, name, description, now);
  }
}
