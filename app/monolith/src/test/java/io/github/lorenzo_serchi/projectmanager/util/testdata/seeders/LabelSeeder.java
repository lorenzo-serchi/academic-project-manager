/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.LabelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.LabelModel;

@ApplicationScoped
@Transactional
public class LabelSeeder {

  private static final int DEFAULT_CHILDREN_COUNT = 3;

  private final SpaceSeeder spaceSeeder;
  private final LabelGenerator labelGenerator;

  @Inject
  LabelSeeder(@Nonnull SpaceSeeder spaceSeeder, @Nonnull LabelGenerator labelGenerator) {
    this.spaceSeeder = spaceSeeder;
    this.labelGenerator = labelGenerator;
  }

  public @Nonnull Label createLabel() {
    final Space space = spaceSeeder.createSpace();
    return labelGenerator.generateLabel(space, emptySet(), LabelModel.ofDefault());
  }

  public @Nonnull Label createLabel(@Nonnull Space space) {
    return labelGenerator.generateLabel(space, emptySet(), LabelModel.ofDefault());
  }

  public @Nonnull Label createLabel(@Nonnull LabelModel labelModel) {
    final Space space = spaceSeeder.createSpace();
    return labelGenerator.generateLabel(space, emptySet(), labelModel);
  }

  public @Nonnull Label createChildLabel(@Nonnull Label parentLabel) {
    return labelGenerator.generateLabel(
        parentLabel.getSpace(), parentLabel, LabelModel.ofDefault());
  }

  public @Nonnull Set<Label> createChildrenLabels(@Nonnull Label parentLabel) {
    final Set<Label> result = new HashSet<>();
    for (int i = 0; i < DEFAULT_CHILDREN_COUNT; i++) {
      result.add(
          labelGenerator.generateLabel(
              parentLabel.getSpace(), parentLabel, LabelModel.ofDefault()));
    }
    return result;
  }

  public @Nonnull Set<Label> createLabels() {
    final Space space = spaceSeeder.createSpace();
    return labelGenerator.generateLabels(space, LabelModel.ofDefault());
  }

  public @Nonnull Set<Label> createLabels(@Nonnull Space space) {
    return labelGenerator.generateLabels(space, LabelModel.ofDefault());
  }

  public @Nonnull Set<Label> createLabels(@Nonnull LabelModel labelModel) {
    final Space space = spaceSeeder.createSpace();
    return labelGenerator.generateLabels(space, labelModel);
  }

  public @Nonnull Set<Label> createLabels(@Nonnull Space space, int count) {
    return labelGenerator.generateLabels(space, LabelModel.ofDefault(), count);
  }

  public @Nonnull Set<Label> createLabels(@Nonnull Space space, @Nonnull LabelModel labelModel) {
    return labelGenerator.generateLabels(space, labelModel);
  }
}
