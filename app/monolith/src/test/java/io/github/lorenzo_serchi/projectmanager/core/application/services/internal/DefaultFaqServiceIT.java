/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com> 
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq.FaqLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqException.FaqError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException.SpaceError;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.FaqGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.FaqModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.FaqSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultFaqServiceIT extends ApplicationServiceIT {

  private static final int SPACE_MAX_FAQS = 50;
  private static final int FAQ_MAX_LABELS = 15;

  @Inject TransactionUtils txUtils;
  @Inject FaqSeeder faqSeeder;
  @Inject FaqGenerator faqGenerator;
  @Inject FaqRepository faqRepository;
  @Inject LabelSeeder labelSeeder;
  @Inject SpaceSeeder spaceSeeder;

  // SUT
  @Inject DefaultFaqService faqService;

  @Test
  void successfully_creates_a_faq() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // with labels
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a valid FAQ creation command
    final FaqCreationCommand faqCreationCmd =
        faqGenerator.generateFaqCreationCommand(space, FaqModel.ofDefault(), labels).build();

    // When
    final FaqDto createdFaq = faqService.createFaq(faqCreationCmd, FaqFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                faqRepository.loadById(
                    FaqIdExt.of(createdFaq.id()),
                    Loading.with(FaqLoadableField.SPACE).andWith(FaqLoadableField.LABELS).build())))
        .hasValueSatisfying(faq -> {
          assertThat(faq.getSpace().getSpaceId()).isEqualTo(faqCreationCmd.spaceId());
          assertThat(faq.getQuestion()).isEqualTo(faqCreationCmd.question());
          assertThat(faq.getAnswer()).isEqualTo(faqCreationCmd.answer());
          assertThat(faq.isDrafted()).isEqualTo(faqCreationCmd.drafted());
          assertThat(faq.getLabels().stream().map(Label::getLabelId).collect(Collectors.toSet()))
              .containsExactlyInAnyOrderElementsOf(faqCreationCmd.labelIds());
        });
  }

  @Test
  void creates_a_faq_only_if_the_question_is_unique() {
    // Given
    // an existing FAQ
    final Faq existingFaq = faqSeeder.createFaq();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(existingFaq.getSpace());

    // a FAQ creation command with answer equal to that of the existing FAQ
    final FaqCreationCommand faqCreationCmd =
        faqGenerator
            .generateFaqCreationCommand(
                existingFaq.getSpace(),
                FaqModel.newBuilder().question(existingFaq.getQuestion()).build(),
                labels)
            .build();

    // Then
    assertThatThrownBy(() -> faqService.createFaq(faqCreationCmd, FaqFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            FaqException.class,
            e -> assertThat(e.domainError()).isEqualTo(FaqError.EXISTS_WITH_QUESTION));
  }

  @Test
  void creates_a_faq_only_if_the_space_has_not_reached_its_maximum_allowed_faqs() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // SPACE_MAX_FAQS FAQs in the space
    faqSeeder.createFaqs(space, labels, SPACE_MAX_FAQS);

    // a valid FAQ creation command
    final FaqCreationCommand faqCreationCmd =
        faqGenerator.generateFaqCreationCommand(space, FaqModel.ofDefault(), labels).build();

    // Then
    assertThatThrownBy(() -> faqService.createFaq(faqCreationCmd, FaqFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            SpaceException.class,
            e -> assertThat(e.domainError()).isEqualTo(SpaceError.FAQS_LIMIT_REACHED));
  }

  @Test
  void successfully_changes_the_faq_question() {
    // Given
    // a FAQ
    final Faq faq = faqSeeder.createFaq();

    // a valid command that updates the FAQ's question
    final FaqUpdateCommand updateCmd =
        FaqUpdateCommand.newBuilder(faq.getFaqId())
            .question(
                ModelGenerator.fromModel(FaqModel.ofDefault()).generateField(FaqModel::question))
            .build();

    // When
    faqService.updateFaq(updateCmd, FaqFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> faqRepository.loadById(faq.getFaqId()).map(Faq::getQuestion)))
        .contains(updateCmd.question().get());
  }

  @Test
  void changes_the_faq_question_only_if_the_new_question_is_unique() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // two FAQs in the same space
    final Faq firstFaq = faqSeeder.createFaq(space);
    final Faq secondFaq = faqSeeder.createFaq(space);

    // a command that updates the second FAQ's question to that of the first
    final FaqUpdateCommand updateCmd =
        FaqUpdateCommand.newBuilder(secondFaq.getFaqId()).question(firstFaq.getQuestion()).build();

    // Then
    assertThatThrownBy(() -> faqService.updateFaq(updateCmd, FaqFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            FaqException.class,
            e -> assertThat(e.domainError()).isEqualTo(FaqError.EXISTS_WITH_QUESTION));
  }

  @Test
  void successfully_changes_the_faq_answer() {
    // Given
    // a FAQ
    final Faq faq = faqSeeder.createFaq();

    // a valid command that updates the FAQ's answer
    final FaqUpdateCommand updateCmd =
        FaqUpdateCommand.newBuilder(faq.getFaqId())
            .answer(ModelGenerator.fromModel(FaqModel.ofDefault()).generateField(FaqModel::answer))
            .build();

    // When
    faqService.updateFaq(updateCmd, FaqFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> faqRepository.loadById(faq.getFaqId()).map(Faq::getAnswer)))
        .contains(updateCmd.answer().get());
  }

  @Test
  void successfully_drafts_a_faq() {
    // Given
    // an undrafted FAQ
    final Faq faq = faqSeeder.createFaq(FaqModel.ofUndrafted());

    // a valid command that drafts the FAQ
    final FaqUpdateCommand updateCmd =
        FaqUpdateCommand.newBuilder(faq.getFaqId()).drafted(true).build();

    // When
    faqService.updateFaq(updateCmd, FaqFetchOptions.ofDefault());

    // Then
    assertThat(txUtils.runInNewTransaction(() -> faqRepository.loadById(faq.getFaqId())))
        .hasValueSatisfying(updatedFaq -> assertThat(updatedFaq.isDrafted()).isTrue());
  }

  @Test
  void successfully_undrafts_a_faq() {
    // Given
    // a drafted FAQ
    final Faq faq = faqSeeder.createFaq(FaqModel.ofDrafted());

    // a valid command that undrafts the FAQ
    final FaqUpdateCommand updateCmd =
        FaqUpdateCommand.newBuilder(faq.getFaqId()).drafted(false).build();

    // When
    faqService.updateFaq(updateCmd, FaqFetchOptions.ofDefault());

    // Then
    assertThat(txUtils.runInNewTransaction(() -> faqRepository.loadById(faq.getFaqId())))
        .hasValueSatisfying(updatedFaq -> assertThat(updatedFaq.isDrafted()).isFalse());
  }

  @Test
  void successfully_assigns_a_label_to_a_faq() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a FAQ with no labels assigned
    final Faq faq = faqSeeder.createFaq(space, emptySet());

    // a target label
    final Label targetLabel =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                labels.stream()
                    .sorted(Comparator.comparing(Label::getIdNonNull))
                    .toArray(Label[]::new));

    // a valid command that assigns the label to the FAQ
    final FaqLabelAssignmentCommand labelAssignmentCmd =
        new FaqLabelAssignmentCommand(faq.getFaqId(), targetLabel.getLabelId());

    // When
    faqService.addLabelToFaq(labelAssignmentCmd);

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                faqRepository.loadById(
                    faq.getFaqId(), Loading.with(FaqLoadableField.LABELS).build())))
        .hasValueSatisfying(
            updatedFaq -> assertThatCollection(updatedFaq.getLabels()).contains(targetLabel));
  }

  @Test
  void assigns_a_label_to_a_faq_only_if_it_is_not_already_assigned() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a FAQ with some labels assigned
    final Faq faq = faqSeeder.createFaq(space, labels);

    // an already assigned label
    final Label targetLabel =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                faq.getLabels().stream()
                    .sorted(Comparator.comparing(Label::getIdNonNull))
                    .toArray(Label[]::new));

    // a command that re-assigns the label to the FAQ
    final FaqLabelAssignmentCommand labelAssignmentCmd =
        new FaqLabelAssignmentCommand(faq.getFaqId(), targetLabel.getLabelId());

    // Then
    assertThatThrownBy(() -> faqService.addLabelToFaq(labelAssignmentCmd))
        .isInstanceOfSatisfying(
            FaqException.class,
            e -> assertThat(e.domainError()).isEqualTo(FaqError.LABEL_ALREADY_ASSIGNED));
  }

  @Test
  void assigns_a_label_to_a_faq_only_if_its_maximum_number_of_labels_has_not_been_reached() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // FAQ_MAX_LABELS + 1 labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space, FAQ_MAX_LABELS);
    final Label limitBreakingLabel = labelSeeder.createLabel(space);

    // a FAQ with no labels assigned
    final Faq faq = faqSeeder.createFaq(space);

    // FAQ_MAX_LABELS labels assigned to the FAQ
    for (Label label : labels) {
      faqService.addLabelToFaq(new FaqLabelAssignmentCommand(faq.getFaqId(), label.getLabelId()));
    }

    // Then
    assertThatThrownBy(() ->
            faqService.addLabelToFaq(
                new FaqLabelAssignmentCommand(faq.getFaqId(), limitBreakingLabel.getLabelId())))
        .isInstanceOfSatisfying(
            FaqException.class,
            e -> assertThat(e.domainError()).isEqualTo(FaqError.LABELS_LIMIT_REACHED));
  }

  @Test
  void successfully_removes_a_label_from_a_faq() {
    // Given
    // a FAQ
    final Faq faq = faqSeeder.createPopulatedFaq();

    // a target label to remove
    final Label targetLabel =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                faq.getLabels().stream()
                    .sorted(Comparator.comparing(Label::getIdNonNull))
                    .toArray(Label[]::new));

    // a valid command that removes the label from the FAQ
    final FaqLabelAssignmentCommand labelRemovalCommand =
        new FaqLabelAssignmentCommand(faq.getFaqId(), targetLabel.getLabelId());

    // When
    faqService.removeLabelFromFaq(labelRemovalCommand);

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                faqRepository.loadById(
                    faq.getFaqId(), Loading.with(FaqLoadableField.LABELS).build())))
        .hasValueSatisfying(updatedFaq -> {
          assertThatCollection(updatedFaq.getLabels()).doesNotContain(targetLabel);
        });
  }
}
