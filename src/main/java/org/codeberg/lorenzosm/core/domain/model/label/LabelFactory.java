/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.label;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

public final class LabelFactory extends DomainModelFactory {

  private LabelFactory() {}

  public static @Nonnull Label.Builder initializeLabel(
      @Nonnull Space space, @Nonnull LabelName name, @Nonnull LabelDescription description) {
    return Label.newBuilder(LabelId.of(randomId()), space, name, description);
  }
}
