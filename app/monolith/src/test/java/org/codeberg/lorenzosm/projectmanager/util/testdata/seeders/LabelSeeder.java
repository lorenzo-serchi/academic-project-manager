/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.LabelGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.LabelModel;

@ApplicationScoped
@Transactional(TxType.REQUIRES_NEW)
public class LabelSeeder {

  private final SpaceSeeder spaceSeeder;
  private final LabelGenerator labelGenerator;

  @Inject
  LabelSeeder(@Nonnull SpaceSeeder spaceSeeder, @Nonnull LabelGenerator labelGenerator) {
    this.spaceSeeder = spaceSeeder;
    this.labelGenerator = labelGenerator;
  }

  public @Nonnull Set<Label> createLabels() {
    final Space space = spaceSeeder.createSpace();
    return labelGenerator.generateLabels(space, LabelModel.ofDefault());
  }

  public @Nonnull Set<Label> createLabels(@Nonnull Space space) {
    return labelGenerator.generateLabels(space, LabelModel.ofDefault());
  }

  public @Nonnull Set<Label> createLabels(@Nonnull Space space, @Nonnull LabelModel labelModel) {
    return labelGenerator.generateLabels(space, labelModel);
  }
}
