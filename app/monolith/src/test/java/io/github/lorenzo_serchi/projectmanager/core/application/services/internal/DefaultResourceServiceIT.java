/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceAssignmentIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsArchiveFolder;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsTombstoned;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberIsLeaderOfTheTeam;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberIsMemberOfTheTeam;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Comparator;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.Tombstoned;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AssignmentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceCreationParameters;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentService;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceMemberService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource.ResourceLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException.ResourceError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.ResourceGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.ResourceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AssignmentSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.ResourceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultResourceServiceIT extends ApplicationServiceIT {

  private static final int ASSIGNMENT_MAX_RESOURCES = 100;
  private static final int RESOURCE_MAX_LABELS = 10;
  private static final int RESOURCE_MAX_DEPTH = 20;
  private static final int RESOURCE_MAX_CHILDREN = 50;

  @Inject TransactionUtils txUtils;
  @Inject AssignmentSeeder assignmentSeeder;
  @Inject AssignmentService assignmentService;
  @Inject AssignmentRepository assignmentRepository;
  @Inject ResourceSeeder resourceSeeder;
  @Inject ResourceGenerator resourceGenerator;
  @Inject ResourceRepository resourceRepository;
  @Inject SpaceMemberService spaceMemberService;
  @Inject SpaceMemberRepository spaceMemberRepository;
  @Inject SpaceSeeder spaceSeeder;
  @Inject LabelSeeder labelSeeder;

  // SUT
  @Inject DefaultResourceService resourceService;

  @Test
  void successfully_creates_a_resource() {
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

    // a valid resource creation command
    final ResourceCreationCommand creationCmd =
        txUtils.runInNewTransaction(() ->
            resourceGenerator
                .generateResourceCreationCommand(
                    assignment,
                    assignmentParticipants,
                    emptySet(),
                    emptySet(),
                    ResourceModel.ofDefault())
                .build());

    // When
    final ResourceDto createdResource =
        resourceService.createResource(creationCmd, ResourceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                resourceRepository.loadById(
                    ResourceIdExt.of(createdResource.id()),
                    Loading.with(ResourceLoadableField.ASSIGNMENT)
                        .andWith(ResourceLoadableField.PARENT_FOLDER)
                        .build())))
        .hasValueSatisfying(resource -> {
          assertThat(resource.getAssignment().getAssignmentId())
              .isEqualTo(creationCmd.assignmentId());
          if (creationCmd.parentFolderId() == null) {
            assertThat(resource.getParent().isHomeFolder()).isTrue();
          } else {
            assertThat(resource.getParentId()).isEqualTo(creationCmd.parentFolderId());
          }
          assertThat(resource.getName()).isEqualTo(creationCmd.name());
          assertThat(resource.getData())
              .isEqualTo(creationCmd.data() != null ? creationCmd.data().getBytes() : null);
          assertThat(resource.getCreatorUserId()).isEqualTo(creationCmd.creatorId());
        });
  }

  @Test
  void creates_a_resource_only_if_the_assignment_is_active() {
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

    // a valid resource creation command
    final ResourceCreationCommand creationCmd =
        txUtils.runInNewTransaction(() ->
            resourceGenerator
                .generateResourceCreationCommand(
                    assignment,
                    assignmentParticipants,
                    emptySet(),
                    emptySet(),
                    ResourceModel.ofDefault())
                .build());

    // Then
    assertThatThrownBy(
            () -> resourceService.createResource(creationCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(ResourceError.NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT));
  }

  @Test
  void creates_a_resource_only_if_the_name_is_unique_in_the_parent_folder() {
    // Given
    // a parent folder
    final Resource parentFolder = resourceSeeder.createResource(ResourceModel.ofFolder());

    // a child
    final Resource siblingResource =
        resourceSeeder.createResource(parentFolder, ResourceModel.ofDefault());

    // the participants in the assignment
    final Set<SpaceMember> assignmentParticipants =
        txUtils.runInNewTransaction(() ->
            assignmentRepository
                .loadById(parentFolder.getAssignment().getAssignmentId())
                .map(Assignment::getParticipants)
                .orElseThrow());

    // a resource creation command with name equal to that of the sibling resource
    final ResourceCreationCommand creationCmd =
        txUtils.runInNewTransaction(() ->
            resourceGenerator
                .generateResourceCreationCommand(
                    parentFolder.getAssignment(),
                    assignmentParticipants,
                    emptySet(),
                    emptySet(),
                    ResourceModel.ofDefault())
                .resourceParameters(
                    new ResourceCreationParameters(
                        parentFolder.getResourceId(),
                        siblingResource.getName(),
                        ModelGenerator.fromModel(ResourceModel.ofDefault())
                            .generateNullableField(ResourceModel::data)))
                .build());

    // Then
    assertThatThrownBy(
            () -> resourceService.createResource(creationCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e -> assertThat(e.domainError()).isEqualTo(ResourceError.EXISTS_WITH_NAME));
  }

  @Test
  void creates_a_resource_only_if_the_assignment_has_not_reached_its_maximum_allowed_resources() {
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

    // ASSIGNMENT_MAX_RESOURCES resources in an assignment
    // excludes already created Root, Home, Trash, and Archive folders
    resourceSeeder.createResources(assignment, ASSIGNMENT_MAX_RESOURCES - 4);

    // a valid resource creation command
    final ResourceCreationCommand creationCmd =
        txUtils.runInNewTransaction(() ->
            resourceGenerator
                .generateResourceCreationCommand(
                    assignment,
                    assignmentParticipants,
                    emptySet(),
                    emptySet(),
                    ResourceModel.ofDefault())
                .build());

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> resourceService.createResource(creationCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOf(AssignmentException.class);
  }

  @Test
  void creates_a_resource_only_if_the_team_member_that_creates_it_has_not_left_the_space() {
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

    // a valid resource creation command
    final ResourceCreationCommand creationCmd =
        resourceGenerator
            .generateResourceCreationCommand(
                assignment, Set.of(teamMember), emptySet(), emptySet(), ResourceModel.ofDefault())
            .creatorId(teamMember.getUserId())
            .build();

    // Then
    assertThatThrownBy(
            () -> resourceService.createResource(creationCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOf(ResourceException.class);
  }

  @Test
  void
      creates_a_child_resource_only_if_the_resulting_tree_would_have_depth_less_than_the_maximum_allowed() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // the assigned team's leader
    final SpaceMember teamLeader =
        txUtils.runInNewTransaction(() ->
            spaceMemberRepository
                .loadBy(spaceMemberIsLeaderOfTheTeam(assignment.getTeam()))
                .orElseThrow());

    // a hierarchy of resources with depth of RESOURCE_MAX_DEPTH
    Resource parentFolder =
        resourceSeeder.createResource(assignment, teamLeader, ResourceModel.ofFolder());
    // NULL -> Root (0) -> Home (1) -> parentFolder (2) => tree has depth 3 already
    for (int i = 0; i < RESOURCE_MAX_DEPTH - 3; i++) {
      parentFolder =
          resourceSeeder.createResource(parentFolder, teamLeader, ResourceModel.ofFolder());
    }

    // a resource creation command with the leaf of the hierarchy as parent
    final ResourceCreationCommand creationCmd =
        resourceGenerator
            .generateResourceCreationCommand(
                assignment, parentFolder, teamLeader, emptySet(), ResourceModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(
            () -> resourceService.createResource(creationCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e -> assertThat(e.domainError()).isEqualTo(ResourceError.DEPTH_LIMIT_REACHED));
  }

  @Test
  void
      creates_a_child_resource_only_if_the_target_parent_would_have_less_children_than_the_maximum_allowed() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // the assigned team's leader
    final SpaceMember teamLeader =
        txUtils.runInNewTransaction(() ->
            spaceMemberRepository
                .loadBy(spaceMemberIsLeaderOfTheTeam(assignment.getTeam()))
                .orElseThrow());

    // a folder with RESOURCE_MAX_CHILDREN children
    final Resource parentFolder =
        txUtils.runInNewTransaction(() -> {
          final Resource parent =
              resourceSeeder.createResource(assignment, teamLeader, ResourceModel.ofFolder());
          for (int i = 0; i < RESOURCE_MAX_CHILDREN; i++) {
            resourceSeeder.createResource(parent, teamLeader, ResourceModel.ofFolder());
          }
          return parent;
        });

    // a resource creation command with the folder as parent
    final ResourceCreationCommand creationCmd =
        resourceGenerator
            .generateResourceCreationCommand(
                assignment, parentFolder, teamLeader, emptySet(), ResourceModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(
            () -> resourceService.createResource(creationCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e -> assertThat(e.domainError()).isEqualTo(ResourceError.CHILDREN_LIMIT_REACHED));
  }

  @Test
  void successfully_changes_the_resource_name() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a resource in the assignment
    final Resource resource = resourceSeeder.createResource(assignment);

    // a valid command that updates the resource's name
    final ResourceUpdateCommand updateCmd =
        ResourceUpdateCommand.newBuilder(resource.getResourceId())
            .name(
                ModelGenerator.fromModel(ResourceModel.ofDefault())
                    .generateField(ResourceModel::name))
            .actorUserId(resource.getCreatorUserId())
            .build();

    // When
    resourceService.updateResource(updateCmd, ResourceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> resourceRepository.loadById(resource.getResourceId()).map(Resource::getName)))
        .contains(updateCmd.name().get());
  }

  @Test
  void changes_the_resource_name_only_if_the_new_name_is_unique() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // the assigned team's leader
    final SpaceMember teamLeader =
        txUtils.runInNewTransaction(() ->
            spaceMemberRepository
                .loadBy(spaceMemberIsLeaderOfTheTeam(assignment.getTeam()))
                .orElseThrow());

    // a parent folder
    final Resource parentFolder =
        resourceSeeder.createResource(assignment, ResourceModel.ofFolder());

    // two sibling resources
    final Resource firstResource = resourceSeeder.createResource(parentFolder, teamLeader);
    final Resource secondResource = resourceSeeder.createResource(parentFolder, teamLeader);

    // a command that updates the second resource's name to that of the first
    final ResourceUpdateCommand updateCmd =
        ResourceUpdateCommand.newBuilder(secondResource.getResourceId())
            .name(firstResource.getName())
            .actorUserId(secondResource.getCreatorUserId())
            .build();

    // Then
    assertThatThrownBy(
            () -> resourceService.updateResource(updateCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e -> assertThat(e.domainError()).isEqualTo(ResourceError.EXISTS_WITH_NAME));
  }

  @Test
  void changes_the_resource_name_only_if_the_team_member_that_created_it_has_not_left_the_space() {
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

    // a resource they have created
    final Resource resource = resourceSeeder.createResource(assignment, teamMember);

    // the participant leaves the space
    spaceMemberService.leaveSpace(teamMember.getSpaceMemberId());

    // a valid command that updates the resource's name
    final ResourceUpdateCommand updateCmd =
        ResourceUpdateCommand.newBuilder(resource.getResourceId())
            .name(
                ModelGenerator.fromModel(ResourceModel.ofDefault())
                    .generateField(ResourceModel::name))
            .actorUserId(teamMember.getUserId())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> resourceService.updateResource(updateCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOf(ResourceException.class);
  }

  @Test
  void successfully_moves_a_resource() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a target folder and a resource in the assignment
    final Resource folder = resourceSeeder.createResource(assignment, ResourceModel.ofFolder());
    final Resource resource = resourceSeeder.createResource(assignment);

    // a valid command that moves the resource to be a child of the folder
    final ResourceUpdateCommand updateCmd =
        ResourceUpdateCommand.newBuilder(resource.getResourceId())
            .parentFolderId(folder.getResourceId())
            .actorUserId(resource.getCreatorUserId())
            .build();

    // When
    resourceService.updateResource(updateCmd, ResourceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                resourceRepository.loadById(
                    resource.getResourceId(),
                    Loading.with(ResourceLoadableField.PARENT_FOLDER).build())))
        .hasValueSatisfying(updatedResource ->
            assertThat(updatedResource.getParentId()).isEqualTo(folder.getResourceId()));
  }

  // TODO [test] write a test that checks all descendants are treated together
  @Test
  void successfully_archives_a_resource() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // the Archive folder of the assignment
    final Resource archiveFolder =
        txUtils.runInNewTransaction(() ->
            resourceRepository
                .loadBy(resourceAssignmentIs(assignment).and(resourceIsArchiveFolder()))
                .orElseThrow());

    // a resource in the assignment
    final Resource resource = resourceSeeder.createResource(assignment);

    // When
    resourceService.updateResource(
        ResourceUpdateCommand.newBuilder(resource.getResourceId())
            .parentFolderId(archiveFolder.getResourceId())
            .actorUserId(resource.getCreatorUserId())
            .build(),
        ResourceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> resourceRepository.loadById(resource.getResourceId())))
        .hasValueSatisfying(updatedResource -> assertThat(updatedResource.isArchived()));
  }

  @Test
  void successfully_moves_a_resource_to_the_trash_folder() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a resource in the assignment
    final Resource resource = resourceSeeder.createResource(assignment);

    // When
    resourceService.tombstoneResource(resource.getResourceId(), resource.getCreatorUserId());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                resourceRepository.exists(
                    resourceIdIs(resource.getResourceId()).and(resourceIsTombstoned()),
                    Tombstoned.INCLUDE)))
        .isTrue();
  }

  @Test
  void moves_a_resource_only_if_the_resulting_tree_does_not_violate_the_maximum_depth_limit() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // the assigned team's leader
    final SpaceMember teamLeader =
        txUtils.runInNewTransaction(() ->
            spaceMemberRepository
                .loadBy(spaceMemberIsLeaderOfTheTeam(assignment.getTeam()))
                .orElseThrow());

    // a hierarchy of resources with depth of RESOURCE_MAX_DEPTH
    Resource parentFolder =
        resourceSeeder.createResource(assignment, teamLeader, ResourceModel.ofFolder());
    // NULL -> Root (0) -> Home (1) -> parentFolder (2) => tree has depth 3 already
    for (int i = 0; i < RESOURCE_MAX_DEPTH - 3; i++) {
      parentFolder =
          resourceSeeder.createResource(parentFolder, teamLeader, ResourceModel.ofFolder());
    }

    // a resource to be moved
    final Resource resource = resourceSeeder.createResource(assignment, teamLeader);

    // a valid command that moves the resource to be a child of the folder
    final ResourceUpdateCommand updateCmd =
        ResourceUpdateCommand.newBuilder(resource.getResourceId())
            .parentFolderId(parentFolder.getResourceId())
            .actorUserId(resource.getCreatorUserId())
            .build();

    // Then
    assertThatThrownBy(
            () -> resourceService.updateResource(updateCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e -> assertThat(e.domainError()).isEqualTo(ResourceError.DEPTH_LIMIT_REACHED));
  }

  @Test
  void
      moves_a_resource_only_if_it_would_not_violate_the_maximum_children_allowed_for_the_target_folder() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // the assigned team's leader
    final SpaceMember teamLeader =
        txUtils.runInNewTransaction(() ->
            spaceMemberRepository
                .loadBy(spaceMemberIsLeaderOfTheTeam(assignment.getTeam()))
                .orElseThrow());

    // a folder with RESOURCE_MAX_CHILDREN children
    final Resource parentFolder =
        txUtils.runInNewTransaction(() -> {
          final Resource parent =
              resourceSeeder.createResource(assignment, teamLeader, ResourceModel.ofFolder());
          for (int i = 0; i < RESOURCE_MAX_CHILDREN; i++) {
            resourceSeeder.createResource(parent, teamLeader, ResourceModel.ofFolder());
          }
          return parent;
        });

    // a resource to be moved
    final Resource resource = resourceSeeder.createResource(assignment, teamLeader);

    // a valid command that moves the resource to be a child of the folder
    final ResourceUpdateCommand updateCmd =
        ResourceUpdateCommand.newBuilder(resource.getResourceId())
            .parentFolderId(parentFolder.getResourceId())
            .actorUserId(resource.getCreatorUserId())
            .build();

    // Then
    assertThatThrownBy(
            () -> resourceService.updateResource(updateCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e -> assertThat(e.domainError()).isEqualTo(ResourceError.CHILDREN_LIMIT_REACHED));
  }

  @Test
  void moves_a_resource_only_if_its_assignment_is_active() {
    // Given
    // an initially active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // with a target folder and a resource to be moved
    final Resource folder = resourceSeeder.createResource(assignment, ResourceModel.ofFolder());
    final Resource resource = resourceSeeder.createResource(assignment);

    // grade (archive) the assignment
    assignmentService.updateAssignment(
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .score(
                ModelGenerator.fromModel(AssignmentModel.ofDefault())
                    .generateField(AssignmentModel::score))
            .build(),
        AssignmentFetchOptions.ofDefault());

    // a valid command that moves the resource to be a child of the folder
    final ResourceUpdateCommand updateCmd =
        ResourceUpdateCommand.newBuilder(resource.getResourceId())
            .parentFolderId(folder.getResourceId())
            .actorUserId(resource.getCreatorUserId())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> resourceService.updateResource(updateCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOf(ResourceException.class);
  }

  @Test
  void
      moves_a_resource_if_the_team_member_that_created_it_is_the_actor_that_moves_it_but_only_if_they_have_not_left_the_space() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a participant that is a member of the team
    final SpaceMember spaceMember =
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

    // a target folder, and a resource created by the participant
    final Resource folder = resourceSeeder.createResource(assignment, ResourceModel.ofFolder());
    final Resource resource = resourceSeeder.createResource(assignment, spaceMember);

    // the participant leaves the space
    spaceMemberService.leaveSpace(spaceMember.getSpaceMemberId());

    // a valid command that moves the resource to be a child of the folder
    final ResourceUpdateCommand updateCmd =
        ResourceUpdateCommand.newBuilder(resource.getResourceId())
            .parentFolderId(folder.getResourceId())
            .actorUserId(resource.getCreatorUserId())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> resourceService.updateResource(updateCmd, ResourceFetchOptions.ofDefault()))
        .isInstanceOf(ResourceException.class);
  }

  @Test
  void successfully_assigns_a_label_to_a_file() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // an assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // a file with no labels assigned
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // a target label
    final Label targetLabel =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                labels.stream()
                    .sorted(Comparator.comparing(Label::getIdNonNull))
                    .toArray(Label[]::new));

    // a valid command that assigns the label to the file
    final ResourceLabelAssignmentCommand labelAssignmentCmd =
        new ResourceLabelAssignmentCommand(file.getResourceId(), targetLabel.getLabelId());

    // When
    resourceService.addLabelToResource(labelAssignmentCmd);

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                resourceRepository.loadById(
                    file.getResourceId(), Loading.with(ResourceLoadableField.LABELS).build())))
        .hasValueSatisfying(updatedResource ->
            assertThatCollection(updatedResource.getLabels()).contains(targetLabel));
  }

  @Test
  void assigns_a_label_only_to_files() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // an assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // a folder in the assignment
    final Resource folder = resourceSeeder.createResource(assignment, ResourceModel.ofFolder());

    // a target label
    final Label targetLabel =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                labels.stream()
                    .sorted(Comparator.comparing(Label::getIdNonNull))
                    .toArray(Label[]::new));

    // a valid command that assigns the label to the folder
    final ResourceLabelAssignmentCommand labelAssignmentCmd =
        new ResourceLabelAssignmentCommand(folder.getResourceId(), targetLabel.getLabelId());

    // Then
    assertThatThrownBy(() -> resourceService.addLabelToResource(labelAssignmentCmd))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e -> assertThat(e.domainError()).isEqualTo(ResourceError.FOLDERS_CANNOT_HAVE_LABELS));
  }

  @Test
  void assigns_a_label_to_a_file_only_if_it_is_not_already_assigned() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // an assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // a file with no labels assigned
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // a target label
    final Label targetLabel =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                labels.stream()
                    .sorted(Comparator.comparing(Label::getIdNonNull))
                    .toArray(Label[]::new));

    // a valid command that assigns the label to the file
    final ResourceLabelAssignmentCommand labelAssignmentCmd =
        new ResourceLabelAssignmentCommand(file.getResourceId(), targetLabel.getLabelId());

    // an existing label assignment
    resourceService.addLabelToResource(labelAssignmentCmd);

    // Then
    assertThatThrownBy(() -> resourceService.addLabelToResource(labelAssignmentCmd))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e -> assertThat(e.domainError()).isEqualTo(ResourceError.LABEL_ALREADY_ASSIGNED));
  }

  @Test
  void assigns_a_label_to_a_file_only_if_its_maximum_number_of_labels_has_not_been_reached() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // RESOURCE_MAX_LABELS + 1 labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space, RESOURCE_MAX_LABELS);
    final Label limitBreakingLabel = labelSeeder.createLabel(space);

    // an assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // a file with no labels assigned
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // RESOURCE_MAX_LABELS labels assigned to the file
    for (Label label : labels) {
      resourceService.addLabelToResource(
          new ResourceLabelAssignmentCommand(file.getResourceId(), label.getLabelId()));
    }

    // Then
    assertThatThrownBy(() ->
            resourceService.addLabelToResource(
                new ResourceLabelAssignmentCommand(
                    file.getResourceId(), limitBreakingLabel.getLabelId())))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e -> assertThat(e.domainError()).isEqualTo(ResourceError.LABELS_LIMIT_REACHED));
  }

  @Test
  void successfully_removes_a_label_from_a_file() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // an assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // a file
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // a target label
    final Label targetLabel =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                labels.stream()
                    .sorted(Comparator.comparing(Label::getIdNonNull))
                    .toArray(Label[]::new));

    // a valid label assignment command
    final ResourceLabelAssignmentCommand labelAssignmentCmd =
        new ResourceLabelAssignmentCommand(file.getResourceId(), targetLabel.getLabelId());

    // assign the label to the file
    resourceService.addLabelToResource(labelAssignmentCmd);

    // When
    resourceService.removeLabelFromResource(labelAssignmentCmd);

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                resourceRepository.loadById(
                    file.getResourceId(), Loading.with(ResourceLoadableField.LABELS).build())))
        .hasValueSatisfying(updatedFile -> {
          assertThatCollection(updatedFile.getLabels()).doesNotContain(targetLabel);
        });
  }
}
