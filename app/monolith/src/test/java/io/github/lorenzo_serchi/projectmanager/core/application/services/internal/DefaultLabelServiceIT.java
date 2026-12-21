/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label.LabelLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException.LabelError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException.SpaceError;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.LabelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.LabelModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultLabelServiceIT extends ApplicationServiceIT {

  private static final int SPACE_MAX_LABELS = 50;
  private static final int LABEL_MAX_DEPTH = 10;
  private static final int LABEL_MAX_CHILDREN = 30;

  @Inject TransactionUtils txUtils;
  @Inject LabelSeeder labelSeeder;
  @Inject LabelGenerator labelGenerator;
  @Inject LabelRepository labelRepository;
  @Inject SpaceSeeder spaceSeeder;

  // SUT
  @Inject DefaultLabelService labelService;

  @Test
  void successfully_creates_a_label() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // a valid label creation command
    final LabelCreationCommand labelCreationCmd =
        labelGenerator.generateLabelCreationCommand(space, LabelModel.ofDefault()).build();

    // When
    final LabelDto createdLabel =
        labelService.createLabel(labelCreationCmd, LabelFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                labelRepository.loadById(
                    LabelIdExt.of(createdLabel.id()),
                    Loading.with(LabelLoadableField.SPACE).build())))
        .hasValueSatisfying(label -> {
          assertThat(label.getSpace().getSpaceId()).isEqualTo(labelCreationCmd.spaceId());
          assertThat(label.getName()).isEqualTo(labelCreationCmd.name());
          assertThat(label.getDescription()).isEqualTo(labelCreationCmd.description());
          assertThat(label.getColor()).isEqualTo(labelCreationCmd.color());
        });
  }

  @Test
  void creates_a_label_only_if_the_name_is_unique() {
    // Given
    // an existing label
    final Label existingLabel = labelSeeder.createLabel();

    // a label creation command with name equal to that of the existing label
    final LabelCreationCommand labelCreationCmd =
        labelGenerator
            .generateLabelCreationCommand(existingLabel.getSpace(), LabelModel.ofDefault())
            .name(existingLabel.getName())
            .build();

    // Then
    assertThatThrownBy(
            () -> labelService.createLabel(labelCreationCmd, LabelFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            LabelException.class,
            e -> assertThat(e.domainError()).isEqualTo(LabelError.EXISTS_WITH_NAME));
  }

  @Test
  void creates_a_label_only_if_the_space_has_not_reached_its_maximum_allowed_labels() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // SPACE_MAX_LABELS in the space
    labelSeeder.createLabels(space, SPACE_MAX_LABELS);

    // a valid label creation command
    final LabelCreationCommand labelCreationCmd =
        labelGenerator.generateLabelCreationCommand(space, LabelModel.ofDefault()).build();

    // Then
    assertThatThrownBy(
            () -> labelService.createLabel(labelCreationCmd, LabelFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            SpaceException.class,
            e -> assertThat(e.domainError()).isEqualTo(SpaceError.LABELS_LIMIT_REACHED));
  }

  @Test
  void successfully_creates_a_child_label() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // an existing label
    final Label existingLabel = labelSeeder.createLabel(space);

    // a valid label creation command with the existing label as parent
    final LabelCreationCommand labelCreationCmd =
        labelGenerator
            .generateLabelCreationCommand(space, LabelModel.ofDefault())
            .parentLabelId(existingLabel.getLabelId())
            .build();

    // When
    final LabelDto createdLabel =
        labelService.createLabel(labelCreationCmd, LabelFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                labelRepository.loadById(
                    LabelIdExt.of(createdLabel.id()),
                    Loading.with(LabelLoadableField.SPACE)
                        .andWith(LabelLoadableField.PARENT)
                        .build())))
        .hasValueSatisfying(label -> {
          assertThat(label.getSpace().getSpaceId()).isEqualTo(labelCreationCmd.spaceId());
          assertThat(label.getName()).isEqualTo(labelCreationCmd.name());
          assertThat(label.getDescription()).isEqualTo(labelCreationCmd.description());
          assertThat(label.getColor()).isEqualTo(labelCreationCmd.color());
          assertThat(label.getParent().getLabelId()).isEqualTo(labelCreationCmd.parentLabelId());
        });
  }

  @Test
  void creates_a_child_label_only_if_the_parent_has_depth_less_than_the_maximum_allowed() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // a hierarchy of labels with LABEL_MAX_DEPTH depth
    Label parentLabel = labelSeeder.createLabel(space);
    for (int i = 0; i < LABEL_MAX_DEPTH - 1; i++) {
      parentLabel = labelSeeder.createChildLabel(parentLabel);
    }

    // a label creation command with the leaf of the hierarchy as parent
    final LabelCreationCommand labelCreationCmd =
        labelGenerator
            .generateLabelCreationCommand(space, LabelModel.ofDefault())
            .parentLabelId(parentLabel.getLabelId())
            .build();

    // Then
    assertThatThrownBy(
            () -> labelService.createLabel(labelCreationCmd, LabelFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            LabelException.class,
            e -> assertThat(e.domainError()).isEqualTo(LabelError.DEPTH_LIMIT_REACHED));
  }

  @Test
  void creates_a_child_label_only_if_the_parent_has_less_children_than_the_maximum_allowed() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // a parent label with LABEL_MAX_CHILDREN children
    final Label parentLabel =
        txUtils.runInNewTransaction(() -> {
          final Label parent = labelSeeder.createLabel(space);
          for (int i = 0; i < LABEL_MAX_CHILDREN; i++) {
            labelSeeder.createChildLabel(parent);
          }
          return parent;
        });

    // a label creation command with parent set to the existing parent label
    final LabelCreationCommand labelCreationCmd =
        labelGenerator
            .generateLabelCreationCommand(space, LabelModel.ofDefault())
            .parentLabelId(parentLabel.getLabelId())
            .build();

    // Then
    assertThatThrownBy(
            () -> labelService.createLabel(labelCreationCmd, LabelFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            LabelException.class,
            e -> assertThat(e.domainError()).isEqualTo(LabelError.CHILDREN_LIMIT_REACHED));
  }

  @Test
  void successfully_changes_the_label_name() {
    // Given
    // a label
    final Label label = labelSeeder.createLabel();

    // a valid command that updates the label's name
    final LabelUpdateCommand updateCmd =
        LabelUpdateCommand.newBuilder(label.getLabelId())
            .name(ModelGenerator.fromModel(LabelModel.ofDefault()).generateField(LabelModel::name))
            .build();

    // When
    labelService.updateLabel(updateCmd, LabelFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> labelRepository.loadById(label.getLabelId()).map(Label::getName)))
        .contains(updateCmd.name().get());
  }

  @Test
  void changes_the_label_name_only_if_the_new_name_is_unique() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // two labels in the same space
    final Label firstLabel = labelSeeder.createLabel(space);
    final Label secondLabel = labelSeeder.createLabel(space);

    // a command that updates the second label's name to that of the first
    final LabelUpdateCommand updateCmd =
        LabelUpdateCommand.newBuilder(secondLabel.getLabelId()).name(firstLabel.getName()).build();

    // Then
    assertThatThrownBy(() -> labelService.updateLabel(updateCmd, LabelFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            LabelException.class,
            e -> assertThat(e.domainError()).isEqualTo(LabelError.EXISTS_WITH_NAME));
  }

  @Test
  void successfully_changes_the_label_description() {
    // Given
    // a label
    final Label label = labelSeeder.createLabel();

    // a valid command that updates the label's description
    final LabelUpdateCommand updateCmd =
        LabelUpdateCommand.newBuilder(label.getLabelId())
            .description(
                ModelGenerator.fromModel(LabelModel.ofDefault())
                    .generateField(LabelModel::description))
            .build();

    // When
    labelService.updateLabel(updateCmd, LabelFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> labelRepository.loadById(label.getLabelId()).map(Label::getDescription)))
        .contains(updateCmd.description().get());
  }

  @Test
  void successfully_changes_the_label_color() {
    // Given
    // a label
    final Label label = labelSeeder.createLabel();

    // a valid command that updates the label's color
    final LabelUpdateCommand updateCmd =
        LabelUpdateCommand.newBuilder(label.getLabelId())
            .color(
                ModelGenerator.fromModel(LabelModel.ofDefault()).generateField(LabelModel::color))
            .build();

    // When
    labelService.updateLabel(updateCmd, LabelFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> labelRepository.loadById(label.getLabelId()).map(Label::getColor)))
        .contains(updateCmd.color().get());
  }
}
