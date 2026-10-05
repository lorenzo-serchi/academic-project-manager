/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.label;

import static org.assertj.core.api.Assertions.assertThat;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelSpecification.spaceOfTheLabelIs;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.util.persistence.JpaRepositoryIT;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.LabelSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.SpaceSeeder;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class JpaLabelRepositoryIT extends JpaRepositoryIT {

  @Inject LabelSeeder labelSeeder;
  @Inject SpaceSeeder spaceSeeder;

  // SUT
  @Inject LabelRepository labelRepository;

  @Test
  void finds_all_labels_in_a_space() {
    // Given
    // a space with labels
    final Space space = spaceSeeder.createSpace();
    final Set<Label> labels = labelSeeder.createLabels(space);
    final Set<LabelIdExt> targetIds =
        labels.stream().map(Label::getLabelId).collect(Collectors.toSet());

    // other labels
    labelSeeder.createLabels();

    // When
    final List<LabelIdExt> retrievedIds =
        labelRepository.loadAll(spaceOfTheLabelIs(space)).stream().map(Label::getLabelId).toList();

    // Then
    assertThat(retrievedIds)
        .hasSize(targetIds.size())
        .containsExactlyInAnyOrderElementsOf(targetIds);
  }
}
