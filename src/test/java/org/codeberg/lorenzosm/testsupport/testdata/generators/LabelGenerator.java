/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators;

import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomAfterOrAt;
import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomBetween;
import static org.instancio.Select.field;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.instancio.Instancio;
import org.instancio.Model;

public final class LabelGenerator {

  private LabelGenerator() {}

  public static @Nonnull Set<Label> generateLabels(
      @Nonnull Space space, @Nonnull Model<Label> labelModel, int labelCount) {
    final Instant createdAt = randomAfterOrAt(space.getCreatedAt());
    return Instancio.ofSet(labelModel)
        .size(labelCount)
        .set(field(Label::getSpace), space)
        .set(field(Label::getCreatedAt), createdAt)
        .set(field(Label::getModifiedAt), randomBetween(createdAt, Instant.now()))
        .create();
  }
}
