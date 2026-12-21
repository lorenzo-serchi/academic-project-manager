/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberIsMemberOfTheTeam;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AssignmentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentService;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceMemberService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic.TopicLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException.TopicError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicRepository;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.TopicGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TopicModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AssignmentSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TopicSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultTopicServiceIT extends ApplicationServiceIT {

  private static final int ASSIGNMENT_MAX_TOPICS = 100;

  @Inject TransactionUtils txUtils;
  @Inject AssignmentSeeder assignmentSeeder;
  @Inject TopicSeeder topicSeeder;
  @Inject TopicGenerator topicGenerator;
  @Inject TopicRepository topicRepository;
  @Inject AssignmentService assignmentService;
  @Inject AssignmentRepository assignmentRepository;
  @Inject SpaceSeeder spaceSeeder;
  @Inject LabelSeeder labelSeeder;
  @Inject SpaceMemberService spaceMemberService;
  @Inject SpaceMemberRepository spaceMemberRepository;

  // SUT
  @Inject DefaultTopicService topicService;

  @Test
  void successfully_creates_a_topic() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // an active assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // its participants
    final Set<SpaceMember> assignmentParticipants =
        txUtils.runInNewTransaction(() ->
            assignmentRepository
                .loadById(assignment.getAssignmentId())
                .map(Assignment::getParticipants)
                .orElseThrow());

    // a valid topic creation command
    final TopicCreationCommand topicCreationCmd =
        topicGenerator
            .generateTopicCreationCommand(
                assignment, assignmentParticipants, labels, TopicModel.ofDefault())
            .build();

    // When
    final TopicDto createdTopic =
        topicService.createTopic(topicCreationCmd, TopicFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                topicRepository.loadById(
                    TopicIdExt.of(createdTopic.id()),
                    Loading.with(TopicLoadableField.ASSIGNMENT)
                        .andWith(TopicLoadableField.LABELS)
                        .build())))
        .hasValueSatisfying(topic -> {
          assertThat(topic.getAssignment().getAssignmentId())
              .isEqualTo(topicCreationCmd.assignmentId());
          assertThat(topic.getTitle()).isEqualTo(topicCreationCmd.title());
          assertThat(topic.getBody()).isEqualTo(topicCreationCmd.body());
          assertThat(topic.getCreatorUserId()).isEqualTo(topicCreationCmd.creatorUserId());
          assertThat(topic.getUrgency()).isEqualTo(topicCreationCmd.urgency());
          assertThat(topic.getLabels().stream().map(Label::getLabelId).collect(Collectors.toSet()))
              .containsExactlyInAnyOrderElementsOf(topicCreationCmd.labelIds());
        });
  }

  @Test
  void creates_a_topic_only_if_the_assignment_is_active() {
    // Given
    // an archived assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofArchived());

    // its participants
    final Set<SpaceMember> assignmentParticipants =
        txUtils.runInNewTransaction(() ->
            assignmentRepository
                .loadById(assignment.getAssignmentId())
                .map(Assignment::getParticipants)
                .orElseThrow());

    // a valid topic creation command
    final TopicCreationCommand topicCreationCmd =
        topicGenerator
            .generateTopicCreationCommand(
                assignment, assignmentParticipants, emptySet(), TopicModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(
            () -> topicService.createTopic(topicCreationCmd, TopicFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TopicException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(TopicError.NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT));
  }

  @Test
  void creates_a_topic_only_if_the_title_is_unique() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // its participants
    final Set<SpaceMember> assignmentParticipants =
        txUtils.runInNewTransaction(() ->
            assignmentRepository
                .loadById(assignment.getAssignmentId())
                .map(Assignment::getParticipants)
                .orElseThrow());

    // an existing topic
    final Topic existingTopic = topicSeeder.createTopic(assignment);

    // a topic creation command with title equal to that of the existing topic
    final TopicCreationCommand topicCreationCmd =
        topicGenerator
            .generateTopicCreationCommand(
                assignment, assignmentParticipants, emptySet(), TopicModel.ofDefault())
            .title(existingTopic.getTitle())
            .build();

    // Then
    assertThatThrownBy(
            () -> topicService.createTopic(topicCreationCmd, TopicFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TopicException.class,
            e -> assertThat(e.domainError()).isEqualTo(TopicError.EXISTS_WITH_TITLE));
  }

  @Test
  void creates_a_topic_only_if_the_assignment_has_not_reached_its_maximum_allowed_topics() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // its participants
    final Set<SpaceMember> assignmentParticipants =
        txUtils.runInNewTransaction(() ->
            assignmentRepository
                .loadById(assignment.getAssignmentId())
                .map(Assignment::getParticipants)
                .orElseThrow());

    // ASSIGNMENT_MAX_TOPICS topics in the assignment
    topicSeeder.createTopics(assignment, ASSIGNMENT_MAX_TOPICS);

    // a valid topic creation command
    final TopicCreationCommand topicCreationCmd =
        topicGenerator
            .generateTopicCreationCommand(
                assignment, assignmentParticipants, emptySet(), TopicModel.ofDefault())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> topicService.createTopic(topicCreationCmd, TopicFetchOptions.ofDefault()))
        .isInstanceOf(AssignmentException.class);
  }

  @Test
  void creates_a_topic_only_if_the_team_member_has_not_left_the_space() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // where a team member has left the space
    final SpaceMember teamMember =
        txUtils.runInNewTransaction(() ->
            GenerationContext.ofDefault()
                .faker()
                .options()
                .option(
                    spaceMemberRepository
                        .loadAll(spaceMemberIsMemberOfTheTeam(assignment.getTeam()))
                        .stream()
                        .sorted(Comparator.comparing(SpaceMember::getIdNonNull))
                        .toArray(SpaceMember[]::new)));
    spaceMemberService.leaveSpace(teamMember.getSpaceMemberId());

    // a valid topic creation command
    final TopicCreationCommand topicCreationCmd =
        topicGenerator
            .generateTopicCreationCommand(
                assignment, Set.of(teamMember), emptySet(), TopicModel.ofDefault())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> topicService.createTopic(topicCreationCmd, TopicFetchOptions.ofDefault()))
        .isInstanceOf(TopicException.class);
  }

  @Test
  void successfully_changes_the_topic_title() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a topic
    final Topic topic = topicSeeder.createTopic(assignment);

    // a valid command that updates the topic's title
    final TopicUpdateCommand updateCmd =
        TopicUpdateCommand.newBuilder(topic.getTopicId())
            .title(
                ModelGenerator.fromModel(TopicModel.ofDefault()).generateField(TopicModel::title))
            .build();

    // When
    topicService.updateTopic(updateCmd, TopicFetchOptions.ofDefault());

    // Then
    assertThat(txUtils.runInNewTransaction(() -> topicRepository.loadById(topic.getTopicId())))
        .hasValueSatisfying(updatedTopic -> {
          assertThat(updatedTopic.getTitle()).isEqualTo(updateCmd.title().get());
          assertThat(updatedTopic.getModifiedAt()).isEqualTo(FakeInstant.NOW);
        });
  }

  @Test
  void changes_the_topic_title_only_if_the_new_name_is_unique() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // two topics in the assignment
    final Topic firstTopic = topicSeeder.createTopic(assignment);
    final Topic secondTopic = topicSeeder.createTopic(assignment);

    // a command that updates the second topic's title to that of the first
    final TopicUpdateCommand updateCmd =
        TopicUpdateCommand.newBuilder(secondTopic.getTopicId())
            .title(firstTopic.getTitle())
            .build();

    // Then
    assertThatThrownBy(() -> topicService.updateTopic(updateCmd, TopicFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TopicException.class,
            e -> assertThat(e.domainError()).isEqualTo(TopicError.EXISTS_WITH_TITLE));
  }

  @Test
  void changes_the_topic_title_only_if_the_team_member_that_created_it_has_not_left_the_space() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a participant that is a member of the team
    final SpaceMember teamMember =
        txUtils.runInNewTransaction(() ->
            GenerationContext.ofDefault()
                .faker()
                .options()
                .option(
                    spaceMemberRepository
                        .loadAll(spaceMemberIsMemberOfTheTeam(assignment.getTeam()))
                        .stream()
                        .sorted(Comparator.comparing(SpaceMember::getIdNonNull))
                        .toArray(SpaceMember[]::new)));

    // a topic by the team member
    final Topic topic = topicSeeder.createTopic(assignment, teamMember);

    // the team member leaves the space
    spaceMemberService.leaveSpace(teamMember.getSpaceMemberId());

    // a valid command that updates the topic's title
    final TopicUpdateCommand updateCmd =
        TopicUpdateCommand.newBuilder(topic.getTopicId())
            .title(
                ModelGenerator.fromModel(TopicModel.ofDefault()).generateField(TopicModel::title))
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() -> topicService.updateTopic(updateCmd, TopicFetchOptions.ofDefault()))
        .isInstanceOf(TopicException.class);
  }

  @Test
  void changes_the_topic_title_only_if_the_assignment_is_active() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a topic
    final Topic topic = topicSeeder.createTopic(assignment);

    // grade (archive) the assignment
    assignmentService.updateAssignment(
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .score(
                ModelGenerator.fromModel(AssignmentModel.ofDefault())
                    .generateField(AssignmentModel::score))
            .build(),
        AssignmentFetchOptions.ofDefault());

    // a valid command that updates the topic's title
    final TopicUpdateCommand updateCmd =
        TopicUpdateCommand.newBuilder(topic.getTopicId())
            .title(
                ModelGenerator.fromModel(TopicModel.ofDefault()).generateField(TopicModel::title))
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() -> topicService.updateTopic(updateCmd, TopicFetchOptions.ofDefault()))
        .isInstanceOf(TopicException.class);
  }

  @Test
  void successfully_changes_the_topic_body() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a topic
    final Topic topic = topicSeeder.createTopic(assignment);

    // a valid command that updates the topic's body
    final TopicUpdateCommand updateCmd =
        TopicUpdateCommand.newBuilder(topic.getTopicId())
            .body(ModelGenerator.fromModel(TopicModel.ofDefault()).generateField(TopicModel::body))
            .build();

    // When
    topicService.updateTopic(updateCmd, TopicFetchOptions.ofDefault());

    // Then
    assertThat(txUtils.runInNewTransaction(() -> topicRepository.loadById(topic.getTopicId())))
        .hasValueSatisfying(updatedTopic -> {
          assertThat(updatedTopic.getBody()).isEqualTo(updateCmd.body().get());
          assertThat(updatedTopic.getModifiedAt()).isEqualTo(FakeInstant.NOW);
        });
  }

  @Test
  void changes_the_topic_body_only_if_the_creator_has_not_left_the_space() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // one of the team's members
    final SpaceMember teamMember =
        txUtils.runInNewTransaction(() ->
            GenerationContext.ofDefault()
                .faker()
                .options()
                .option(
                    spaceMemberRepository
                        .loadAll(spaceMemberIsMemberOfTheTeam(assignment.getTeam()))
                        .stream()
                        .sorted(Comparator.comparing(SpaceMember::getIdNonNull))
                        .toArray(SpaceMember[]::new)));

    // a topic by the team member
    final Topic topic = topicSeeder.createTopic(assignment, teamMember);

    // the team member leaves the space
    spaceMemberService.leaveSpace(teamMember.getSpaceMemberId());

    // a valid command that updates the topic's body
    final TopicUpdateCommand updateCmd =
        TopicUpdateCommand.newBuilder(topic.getTopicId())
            .body(ModelGenerator.fromModel(TopicModel.ofDefault()).generateField(TopicModel::body))
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() -> topicService.updateTopic(updateCmd, TopicFetchOptions.ofDefault()))
        .isInstanceOf(TopicException.class);
  }

  void changes_the_topic_body_only_if_the_assignment_is_active() {
    // TODO [test] implement
  }

  void successfully_changes_the_topic_urgency() {
    // TODO [test] implement
  }

  void changes_the_topic_urgency_only_if_the_assignment_is_active() {
    // TODO [test] implement
  }

  void changes_the_topic_urgency_only_if_the_creator_has_not_left_the_space() {
    // TODO [test] implement
  }

  void successfully_locks_the_topic() {
    // TODO [test] implement
  }

  void locks_the_topic_only_if_the_assignment_is_active() {
    // TODO [test] implement
  }

  void locks_the_topic_only_if_the_creator_has_not_left_the_space() {
    // TODO [test] implement
  }

  void successfully_unlocks_the_topic() {
    // TODO [test] implement
  }

  void unlocks_the_topic_only_if_the_assignment_is_active() {
    // TODO [test] implement
  }

  void unlocks_the_topic_only_if_the_creator_has_not_left_the_space() {
    // TODO [test] implement
  }

  void successfully_assigns_a_label_to_a_topic() {
    // TODO [test] implement
  }

  void assigns_a_label_to_a_topic_only_if_it_is_not_already_assigned() {
    // TODO [test] implement
  }

  void assigns_a_label_to_a_topic_only_if_its_maximum_number_of_labels_has_not_been_reached() {
    // TODO [test] implement
  }

  void successfully_removes_a_label_from_a_topic() {
    // TODO [test] implement
  }
}
