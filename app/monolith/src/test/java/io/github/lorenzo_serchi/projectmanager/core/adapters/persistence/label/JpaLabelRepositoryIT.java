/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label;

import static java.util.stream.Collectors.toMap;
import static org.assertj.core.api.Assertions.assertThat;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelDbIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelHasName;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelHasParent;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelHasParentWithId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsAncestorOf;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsAssignedToFaq;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsAssignedToResource;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsAssignedToTask;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsAssignedToTaskOfAssignment;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsAssignedToTopic;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsDescendantOf;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsTombstoned;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelNameContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.spaceOfTheLabelIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.userIsMemberOfTheSpaceOfTheLabel;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.userIsOrganizerOfTheSpaceOfTheLabel;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.TestUtils;
import io.github.lorenzo_serchi.projectmanager.util.persistence.JpaRepositoryIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.LabelModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.ResourceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AssignmentSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.FaqSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.ResourceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TaskSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TopicSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.UserSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class JpaLabelRepositoryIT extends JpaRepositoryIT {

  @Inject TransactionUtils txUtils;
  @Inject LabelSeeder labelSeeder;
  @Inject UserSeeder userSeeder;
  @Inject SpaceMemberSeeder spaceMemberSeeder;
  @Inject SpaceSeeder spaceSeeder;
  @Inject TopicSeeder topicSeeder;
  @Inject FaqSeeder faqSeeder;
  @Inject ResourceSeeder resourceSeeder;
  @Inject TaskSeeder taskSeeder;
  @Inject AssignmentSeeder assignmentSeeder;
  @Inject ResourceService resourceService;

  // SUT
  @Inject JpaLabelRepository labelRepository;

  @Test
  void finds_all_labels_with_id_from_a_set() {
    // Given
    // target labels
    final Set<Label> targetLabels = labelSeeder.createLabels();

    // non target labels
    labelSeeder.createLabels();

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() ->
            labelRepository.loadAll(
                labelIdIsIn(
                    targetLabels.stream().map(Label::getLabelId).collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(targetLabels);
  }

  @Test
  void finds_all_labels_with_database_id_from_a_set() {
    // Given
    // target labels
    final Set<Label> targetLabels = labelSeeder.createLabels();

    // non target labels
    labelSeeder.createLabels();

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() ->
            labelRepository.loadAll(
                labelDbIdIsIn(
                    targetLabels.stream().map(Label::getIdNonNull).collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(targetLabels);
  }

  @Test
  void finds_all_tombstoned_labels() {
    // Given
    final Set<Label> tombstonedLabels =
        txUtils.runInNewTransaction(() -> {
          // target labels
          final Set<Label> targetLabels = labelSeeder.createLabels();

          // group them by root labels
          final Map<Label, Set<Label>> descendantsByRootLabel =
              targetLabels.stream()
                  .filter(label -> label.getParent() == null)
                  .collect(
                      toMap(
                          Function.identity(),
                          rootLabel ->
                              targetLabels.stream()
                                  .filter(label -> label.isDescendantOf(rootLabel))
                                  .collect(Collectors.toSet())));

          for (Label rootLabel : descendantsByRootLabel.keySet()) {
            rootLabel.tombstone(descendantsByRootLabel.get(rootLabel), FakeInstant.NOW);
          }

          return targetLabels;
        });

    // non target labels
    labelSeeder.createLabels();

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() ->
            labelRepository.loadAll(
                labelIsTombstoned(), EntityLoadStrategy.ofIncludingTombstoned()));

    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(tombstonedLabels);
  }

  @Test
  void finds_the_label_with_a_given_name() {
    // Given
    // a substring
    final String substring = GenerationContext.ofDefault().faker().text().text(1, 10);

    // a target label name containing the substring
    final LabelName labelName =
        LabelName.of(
            TestUtils.insertSubstring(
                LabelModel.getDefaultName().generate(GenerationContext.ofDefault()).getText(),
                substring,
                GenerationContext.ofDefault()));

    // a label with a name containing the substring
    final Label targetLabel =
        labelSeeder.createLabel(LabelModel.newBuilder().name(labelName).build());

    // labels with a name not containing the substring
    labelSeeder.createLabel(
        LabelModel.newBuilder()
            .name(ctx ->
                LabelName.of(
                    Pattern.compile(Pattern.quote(substring))
                        .matcher(LabelModel.getDefaultName().generate(ctx).getText())
                        .replaceAll("")))
            .build());

    // When
    final Optional<Label> retrievedLabel =
        txUtils.runInNewTransaction(() -> labelRepository.loadBy(labelHasName(labelName)));

    assertThat(retrievedLabel).contains(targetLabel);
  }

  @Test
  void finds_all_labels_with_name_containing_a_substring() {
    // Given
    // a substring
    final String substring = GenerationContext.ofDefault().faker().text().text(1, 10);

    // labels with name containing the substring
    final Set<Label> targetLabels =
        labelSeeder.createLabels(
            LabelModel.newBuilder()
                .name(ctx ->
                    LabelName.of(
                        TestUtils.insertSubstringWithRandomCapitalization(
                            LabelModel.getDefaultName().generate(ctx).getText(), substring, ctx)))
                .build());

    // labels with name not containing the substring (case-insensitively)
    labelSeeder.createLabel(
        LabelModel.newBuilder()
            .name(ctx ->
                LabelName.of(
                    Pattern.compile(Pattern.quote(substring), Pattern.CASE_INSENSITIVE)
                        .matcher(LabelModel.getDefaultName().generate(ctx).getText())
                        .replaceAll("")))
            .build());

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() -> labelRepository.loadAll(labelNameContains(substring)));

    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(targetLabels);
  }

  @Test
  void finds_all_descendant_labels_of_a_given_one() {
    // Given
    // a simple hierarchy
    final Label grandparentLabel = labelSeeder.createLabel();
    final Label parentLabel = labelSeeder.createChildLabel(grandparentLabel);
    final Label label = labelSeeder.createChildLabel(parentLabel);
    final Label childLabel = labelSeeder.createChildLabel(label);

    // other labels
    labelSeeder.createLabels(grandparentLabel.getSpace());

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(
            () -> labelRepository.loadAll(labelIsDescendantOf(grandparentLabel)));

    assertThat(retrievedLabels)
        .containsExactlyInAnyOrderElementsOf(Set.of(parentLabel, label, childLabel));
  }

  @Test
  void finds_all_ancestor_labels_of_a_given_one() {
    // Given
    // a simple hierarchy
    final Label grandparentLabel = labelSeeder.createLabel();
    final Label parentLabel = labelSeeder.createChildLabel(grandparentLabel);
    final Label label = labelSeeder.createChildLabel(parentLabel);
    final Label childLabel = labelSeeder.createChildLabel(label);

    // other labels
    labelSeeder.createLabels(grandparentLabel.getSpace());

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() -> labelRepository.loadAll(labelIsAncestorOf(childLabel)));

    assertThat(retrievedLabels)
        .containsExactlyInAnyOrderElementsOf(Set.of(grandparentLabel, parentLabel, label));
  }

  @Test
  void finds_all_labels_with_a_given_parent() {
    // Given
    // a parent label
    final Label parentLabel = labelSeeder.createLabel();

    // children labels
    final Set<Label> childrenLabels = labelSeeder.createChildrenLabels(parentLabel);

    // other labels
    labelSeeder.createLabels(parentLabel.getSpace());

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(
            () -> labelRepository.loadAll(labelHasParentWithId(parentLabel.getLabelId())));

    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(childrenLabels);
  }

  @Test
  void finds_all_labels_with_a_parent() {
    // Given
    // a parent label
    final Label parentLabel = labelSeeder.createLabel();

    // children labels
    final Set<Label> childrenLabels = labelSeeder.createChildrenLabels(parentLabel);

    // a label with no parent
    labelSeeder.createLabel();

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() -> labelRepository.loadAll(labelHasParent(true)));

    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(childrenLabels);
  }

  @Test
  void finds_all_labels_assigned_to_a_topic() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space, Topic.MAX_LABELS);

    // an assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // a topic with some of the labels assigned
    final Topic topic = topicSeeder.createTopic(assignment, labels);

    // a topic with some of the remaining labels assigned
    final Set<Label> remainingLabels =
        labels.stream()
            .filter(label -> !topic.getLabels().contains(label))
            .collect(Collectors.toSet());
    topicSeeder.createTopic(assignment, remainingLabels);

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() -> labelRepository.loadAll(labelIsAssignedToTopic(topic)));

    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(topic.getLabels());
  }

  @Test
  void finds_all_labels_assigned_to_a_faq() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space, Faq.MAX_LABELS);

    // a FAQ with some of the labels assigned
    final Faq faq = faqSeeder.createFaq(space, labels);

    // a FAQ with some of the remaining labels assigned
    final Set<Label> remainingLabels =
        labels.stream()
            .filter(label -> !faq.getLabels().contains(label))
            .collect(Collectors.toSet());
    faqSeeder.createFaq(space, remainingLabels);

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() -> labelRepository.loadAll(labelIsAssignedToFaq(faq)));

    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(faq.getLabels());
  }

  @Test
  void finds_all_labels_assigned_to_a_resource() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // target labels in the space
    final Set<Label> targetLabels = labelSeeder.createLabels(space, Resource.MAX_LABELS);

    // an assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // a file with the target labels assigned
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());
    for (Label label : targetLabels) {
      resourceService.addLabelToResource(
          new ResourceLabelAssignmentCommand(file.getResourceId(), label.getLabelId()));
    }

    // non target labels in the space
    final Set<Label> nonTargetLabels = labelSeeder.createLabels(space);

    // another file with non target labels assigned
    final Resource otherFile = resourceSeeder.createResource(assignment, ResourceModel.ofFile());
    for (Label label : nonTargetLabels) {
      resourceService.addLabelToResource(
          new ResourceLabelAssignmentCommand(otherFile.getResourceId(), label.getLabelId()));
    }

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() -> labelRepository.loadAll(labelIsAssignedToResource(file)));

    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(targetLabels);
  }

  @Test
  void finds_all_labels_assigned_to_a_task() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space, Task.MAX_LABELS);

    // a task with some of the labels assigned
    final Task task = taskSeeder.createTask(space, labels);

    // a task with some of the remaining labels assigned
    final Set<Label> remainingLabels =
        labels.stream()
            .filter(label -> !task.getLabels().contains(label))
            .collect(Collectors.toSet());
    taskSeeder.createTask(space, remainingLabels);

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() -> labelRepository.loadAll(labelIsAssignedToTask(task)));

    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(task.getLabels());
  }

  @Test
  void finds_all_labels_assigned_to_the_task_of_an_assignment() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space, Task.MAX_LABELS);

    // a task with some of the labels assigned
    final Task task = taskSeeder.createTask(space, labels);

    // the assignment of teh task
    final Assignment assignment = assignmentSeeder.createAssignment(task);

    // a task with some of the remaining labels assigned
    final Set<Label> remainingLabels =
        labels.stream()
            .filter(label -> !task.getLabels().contains(label))
            .collect(Collectors.toSet());
    taskSeeder.createTask(space, remainingLabels);

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(
            () -> labelRepository.loadAll(labelIsAssignedToTaskOfAssignment(assignment)));

    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(task.getLabels());
  }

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
        txUtils.runInNewTransaction(() ->
            labelRepository.loadAll(spaceOfTheLabelIs(space)).stream()
                .map(Label::getLabelId)
                .toList());

    // Then
    assertThat(retrievedIds)
        .hasSize(targetIds.size())
        .containsExactlyInAnyOrderElementsOf(targetIds);
  }

  @Test
  void finds_all_labels_in_spaces_where_a_student_is_a_member() {
    // Given
    // a student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // spaces
    final Set<Space> spaces = spaceSeeder.createSpaces(SpaceModel.ofJoinable());

    // labels in the spaces
    final Set<Label> targetLabels =
        spaces.stream()
            .map(space -> labelSeeder.createLabels(space))
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // the student joins the spaces
    spaceMemberSeeder.createSpaceMembers(spaces, student);

    // other labels exist in other spaces
    labelSeeder.createLabels();

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(
            () -> labelRepository.loadAll(userIsMemberOfTheSpaceOfTheLabel(student.getUserId())));

    // Then
    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(targetLabels);
  }

  @Test
  void finds_all_labels_in_spaces_where_a_professor_is_the_organizer() {
    // Given
    // a professor
    final User professor = userSeeder.createUser(UserModel.ofVerifiedProfessor());

    // spaces
    final Set<Space> spaces = spaceSeeder.createSpaces(professor);

    // labels  in the spaces
    final Set<Label> targetLabels =
        spaces.stream()
            .map(space -> labelSeeder.createLabels(space))
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // other labels exist in other spaces
    labelSeeder.createLabels();

    // When
    final Set<Label> retrievedLabels =
        txUtils.runInNewTransaction(() ->
            labelRepository.loadAll(userIsOrganizerOfTheSpaceOfTheLabel(professor.getUserId())));

    // Then
    assertThat(retrievedLabels).containsExactlyInAnyOrderElementsOf(targetLabels);
  }
}
