/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceAssignmentIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsArchiveFolder;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberIsMemberOfTheTeam;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Comparator;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AssignmentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentService;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceService;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceMemberService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException.ResourceError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment.ResourceCommentLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentException.ResourceCommentError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.ResourceCommentGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.ResourceCommentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.ResourceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AssignmentSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.ResourceCommentSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.ResourceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultResourceCommentServiceIT extends ApplicationServiceIT {

  private static final int RESOURCE_MAX_COMMENTS = 100;

  @Inject TransactionUtils txUtils;
  @Inject ResourceCommentSeeder resourceCommentSeeder;
  @Inject ResourceCommentGenerator resourceCommentGenerator;
  @Inject ResourceCommentRepository resourceCommentRepository;
  @Inject AssignmentSeeder assignmentSeeder;
  @Inject AssignmentService assignmentService;
  @Inject ResourceSeeder resourceSeeder;
  @Inject ResourceService resourceService;
  @Inject ResourceRepository resourceRepository;
  @Inject SpaceMemberService spaceMemberService;
  @Inject SpaceMemberRepository spaceMemberRepository;

  // SUT
  @Inject DefaultResourceCommentService resourceCommentService;

  @Test
  void successfully_creates_a_comment_on_a_file() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a file
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // a valid resource comment creation command
    final ResourceCommentCreationCommand creationCmd =
        resourceCommentGenerator.generateResourceCommentCreationCommand(file).build();

    // When
    final ResourceCommentDto createdResourceComment =
        resourceCommentService.createComment(creationCmd, ResourceCommentFetchOptions.ofDefault());

    assertThat(
            txUtils.runInNewTransaction(() ->
                resourceCommentRepository.loadById(
                    ResourceCommentIdExt.of(createdResourceComment.id()),
                    Loading.with(ResourceCommentLoadableField.RESOURCE).build())))
        .hasValueSatisfying(resourceComment -> {
          assertThat(resourceComment.getResource().getResourceId())
              .isEqualTo(creationCmd.resourceId());
          assertThat(resourceComment.getText()).isEqualTo(creationCmd.text());
          assertThat(resourceComment.getCreatorUserId()).isEqualTo(creationCmd.creatorUserId());
        });
  }

  @Test
  void creates_a_comment_on_a_file_only_if_the_assignment_is_active() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a resource
    final Resource resource = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // grade (archive) the assignment
    assignmentService.updateAssignment(
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .score(
                ModelGenerator.fromModel(AssignmentModel.ofDefault())
                    .generateField(AssignmentModel::score))
            .build(),
        AssignmentFetchOptions.ofDefault());

    // a valid resource comment creation command
    final ResourceCommentCreationCommand creationCmd =
        resourceCommentGenerator.generateResourceCommentCreationCommand(resource).build();

    // Then
    assertThatThrownBy(() ->
            resourceCommentService.createComment(
                creationCmd, ResourceCommentFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceCommentException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(ResourceCommentError.NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT));
  }

  @Test
  void creates_a_comment_on_a_file_only_if_it_is_not_in_the_trash_folder() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a file in the Trash folder
    final Resource file =
        txUtils.runInNewTransaction(() -> {
          final Resource resource =
              resourceSeeder.createResource(assignment, ResourceModel.ofFile());

          // move the file to the Trash folder
          resourceService.tombstoneResource(resource.getResourceId(), resource.getCreatorUserId());

          return resource;
        });

    // a valid resource comment creation command
    final ResourceCommentCreationCommand creationCmd =
        resourceCommentGenerator.generateResourceCommentCreationCommand(file).build();

    // Then
    assertThatThrownBy(() ->
            resourceCommentService.createComment(
                creationCmd, ResourceCommentFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceCommentException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(ResourceCommentError.NOT_CREATABLE_ON_DELETED_RESOURCE));
  }

  @Test
  void creates_a_comment_on_a_file_only_if_it_is_not_in_the_archive_folder() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // and its Archive folder
    final Resource archiveFolder =
        txUtils.runInNewTransaction(() ->
            resourceRepository
                .loadBy(resourceAssignmentIs(assignment).and(resourceIsArchiveFolder()))
                .orElseThrow());

    // a file
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // FIXME [maintainability] move this to the ResourceGenerator/ResourceModel (use a
    //  #ofArchivedFile Factory)
    // move the resource to the Archive folder
    resourceService.updateResource(
        ResourceUpdateCommand.newBuilder(file.getResourceId())
            .parentFolderId(archiveFolder.getResourceId())
            .actorUserId(file.getCreatorUserId())
            .build(),
        ResourceFetchOptions.ofDefault());

    // a valid resource comment creation command
    final ResourceCommentCreationCommand creationCmd =
        resourceCommentGenerator.generateResourceCommentCreationCommand(file).build();

    // Then
    assertThatThrownBy(() ->
            resourceCommentService.createComment(
                creationCmd, ResourceCommentFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceCommentException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(ResourceCommentError.NOT_CREATABLE_ON_ARCHIVED_RESOURCE));
  }

  @Test
  void creates_a_comment_only_on_files() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a folder
    final Resource folder = resourceSeeder.createResource(assignment, ResourceModel.ofFolder());

    // a valid resource comment creation command
    final ResourceCommentCreationCommand creationCmd =
        resourceCommentGenerator.generateResourceCommentCreationCommand(folder).build();

    // Then
    assertThatThrownBy(() ->
            resourceCommentService.createComment(
                creationCmd, ResourceCommentFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceCommentException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(ResourceCommentError.NOT_CREATABLE_ON_FOLDERS));
  }

  @Test
  void creates_a_comment_on_a_file_only_if_the_team_member_has_not_left_the_space() {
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

    // a file
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // a valid resource comment creation command
    final ResourceCommentCreationCommand creationCmd =
        resourceCommentGenerator
            .generateResourceCommentCreationCommand(file)
            .creatorUserId(teamMember.getUserId())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() ->
            resourceCommentService.createComment(
                creationCmd, ResourceCommentFetchOptions.ofDefault()))
        .isInstanceOf(ResourceCommentException.class);
  }

  @Test
  void creates_a_comment_on_a_file_only_if_the_maximum_number_of_comments_has_not_been_reached() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a file
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // RESOURCE_MAX_COMMENTS comments on a resource
    resourceCommentSeeder.createResourceComments(file, RESOURCE_MAX_COMMENTS);

    // a valid resource comment creation command
    final ResourceCommentCreationCommand creationCmd =
        resourceCommentGenerator.generateResourceCommentCreationCommand(file).build();

    // Then
    assertThatThrownBy(() ->
            resourceCommentService.createComment(
                creationCmd, ResourceCommentFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceException.class,
            e -> assertThat(e.domainError()).isEqualTo(ResourceError.COMMENTS_LIMIT_REACHED));
  }

  @Test
  void successfully_changes_the_resource_comment_text() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a file in the assignment
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // a comment on the file
    final ResourceComment comment = resourceCommentSeeder.createResourceComment(file);

    // a valid command that updates the resource comment's text
    final ResourceCommentUpdateCommand updateCmd =
        ResourceCommentUpdateCommand.newBuilder(comment.getCommentId())
            .commentText(
                ModelGenerator.fromModel(ResourceCommentModel.ofDefault())
                    .generateField(ResourceCommentModel::text))
            .build();

    // When
    resourceCommentService.updateComment(updateCmd, ResourceCommentFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> resourceCommentRepository.loadById(comment.getCommentId())))
        .hasValueSatisfying(updatedComment ->
            assertThat(updatedComment.getText()).isEqualTo(updateCmd.commentText().get()));
  }

  @Test
  void changes_the_comment_text_only_if_the_file_is_not_in_the_trash_folder() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a comment on a file in the Trash folder
    final ResourceComment resourceComment =
        txUtils.runInNewTransaction(() -> {
          final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

          // a comment on the resource
          final ResourceComment comment = resourceCommentSeeder.createResourceComment(file);

          // move the file to the Trash folder
          resourceService.tombstoneResource(file.getResourceId(), file.getCreatorUserId());

          return comment;
        });

    // a valid command that updates the resource comment's text
    final ResourceCommentUpdateCommand updateCmd =
        ResourceCommentUpdateCommand.newBuilder(resourceComment.getCommentId())
            .commentText(
                ModelGenerator.fromModel(ResourceCommentModel.ofDefault())
                    .generateField(ResourceCommentModel::text))
            .build();

    // Then
    assertThatThrownBy(() ->
            resourceCommentService.updateComment(
                updateCmd, ResourceCommentFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceCommentException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(ResourceCommentError.NOT_CHANGEABLE_ON_DELETED_RESOURCE));
  }

  @Test
  void changes_the_comment_text_only_if_the_file_is_not_in_the_archive_folder() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // the Archive folder of the assignment
    final Resource archiveFolder =
        txUtils.runInNewTransaction(() ->
            resourceRepository
                .loadBy(resourceAssignmentIs(assignment).and(resourceIsArchiveFolder()))
                .orElseThrow());

    // a comment on a file in the Archive folder
    final ResourceComment resourceComment =
        txUtils.runInNewTransaction(() -> {
          final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

          // a comment on the file
          final ResourceComment comment = resourceCommentSeeder.createResourceComment(file);

          // move the file to the Archive folder
          resourceService.updateResource(
              ResourceUpdateCommand.newBuilder(file.getResourceId())
                  .parentFolderId(archiveFolder.getResourceId())
                  .actorUserId(file.getCreatorUserId())
                  .build(),
              ResourceFetchOptions.ofDefault());

          return comment;
        });

    // a valid command that updates the resource comment's text
    final ResourceCommentUpdateCommand updateCmd =
        ResourceCommentUpdateCommand.newBuilder(resourceComment.getCommentId())
            .commentText(
                ModelGenerator.fromModel(ResourceCommentModel.ofDefault())
                    .generateField(ResourceCommentModel::text))
            .build();

    // Then
    assertThatThrownBy(() ->
            resourceCommentService.updateComment(
                updateCmd, ResourceCommentFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceCommentException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(ResourceCommentError.NOT_CHANGEABLE_ON_ARCHIVED_RESOURCE));
  }

  @Test
  void changes_the_resource_comment_text_only_if_the_assignment_is_active() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a file in the assignment
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // a comment on the file
    final ResourceComment comment = resourceCommentSeeder.createResourceComment(file);

    // grade (archive) the assignment
    assignmentService.updateAssignment(
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .score(
                ModelGenerator.fromModel(AssignmentModel.ofDefault())
                    .generateField(AssignmentModel::score))
            .build(),
        AssignmentFetchOptions.ofDefault());

    // a valid command that updates the resource comment's text
    final ResourceCommentUpdateCommand updateCmd =
        ResourceCommentUpdateCommand.newBuilder(comment.getCommentId())
            .commentText(
                ModelGenerator.fromModel(ResourceCommentModel.ofDefault())
                    .generateField(ResourceCommentModel::text))
            .build();

    // Then
    assertThatThrownBy(() ->
            resourceCommentService.updateComment(
                updateCmd, ResourceCommentFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            ResourceCommentException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(ResourceCommentError.NOT_CHANGEABLE_IN_ARCHIVED_ASSIGNMENT));
  }

  @Test
  void
      changes_the_resource_comment_text_only_if_the_team_member_that_created_it_has_not_left_the_space() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a member of the assigned team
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

    // a file in the assignment
    final Resource file = resourceSeeder.createResource(assignment, ResourceModel.ofFile());

    // a comment on the file by the team member
    final ResourceComment comment = resourceCommentSeeder.createResourceComment(file, teamMember);

    // the team member leaves the space
    spaceMemberService.leaveSpace(teamMember.getSpaceMemberId());

    // a valid command that updates the resource comment's text
    final ResourceCommentUpdateCommand updateCmd =
        ResourceCommentUpdateCommand.newBuilder(comment.getCommentId())
            .commentText(
                ModelGenerator.fromModel(ResourceCommentModel.ofDefault())
                    .generateField(ResourceCommentModel::text))
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() ->
            resourceCommentService.updateComment(
                updateCmd, ResourceCommentFetchOptions.ofDefault()))
        .isInstanceOf(ResourceCommentException.class);
  }
}
