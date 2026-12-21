/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resource;

import static java.util.stream.Collectors.toMap;
import static org.assertj.core.api.Assertions.assertThat;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceAssignmentIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceDbIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceFullPathIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceHasLabelInHierarchyOfLabelWithIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsAncestorOf;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsAncestorOfOrEqualTo;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsCreatedBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsDescendantOf;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsDescendantOfOrEqualTo;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceIsTombstoned;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceMediaTypeIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceNameContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceNameIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceParentFolderHasId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourcePathIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceRootStateIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.userIsMemberOfTheSpaceOfTheResource;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.userIsOrganizerOfTheSpaceOfTheResource;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AdvisorAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentService;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceData;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.TestUtils;
import io.github.lorenzo_serchi.projectmanager.util.persistence.JpaRepositoryIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.ResourceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AssignmentSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.ResourceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TeamSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.UserSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class JpaResourceRepositoryIT extends JpaRepositoryIT {

  // TODO [test] write a test for ResourceSpecification.ByTextSearch
  private static final int SYSTEM_CREATED_FOLDERS_COUNT = 4;

  @Inject TransactionUtils txUtils;
  @Inject SpaceSeeder spaceSeeder;
  @Inject SpaceMemberSeeder spaceMemberSeeder;
  @Inject LabelSeeder labelSeeder;
  @Inject ResourceSeeder resourceSeeder;
  @Inject AssignmentSeeder assignmentSeeder;
  @Inject AssignmentService assignmentService;
  @Inject ResourceService resourceService;
  @Inject TeamSeeder teamSeeder;
  @Inject UserSeeder userSeeder;

  // SUT
  @Inject JpaResourceRepository resourceRepository;

  @Test
  void finds_all_resources_with_id_from_a_set() {
    // Given
    // target resources
    final Set<Resource> targetResources = resourceSeeder.createResources();

    // non target resources
    resourceSeeder.createResources();

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(() ->
            resourceRepository.loadAll(
                resourceIdIsIn(
                    targetResources.stream()
                        .map(Resource::getResourceId)
                        .collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedResources).containsExactlyInAnyOrderElementsOf(targetResources);
  }

  @Test
  void finds_all_resources_with_database_id_from_a_set() {
    // Given
    // target resources
    final Set<Resource> targetResources = resourceSeeder.createResources();

    // non target resources
    resourceSeeder.createResources();

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(() ->
            resourceRepository.loadAll(
                resourceDbIdIsIn(
                    targetResources.stream()
                        .map(Resource::getIdNonNull)
                        .collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedResources).containsExactlyInAnyOrderElementsOf(targetResources);
  }

  @Test
  void finds_all_tombstoned_resources() {
    // Given
    // tombstoned resources
    final Set<Resource> tombstonedResources =
        txUtils.runInNewTransaction(() -> {
          final Set<Resource> targetResources = resourceSeeder.createResources();

          // group them by resources in the Home folder
          final Map<Resource, Set<Resource>> descendantsByResourceInHome =
              targetResources.stream()
                  .filter(resource -> resource.getParent().isHomeFolder())
                  .collect(
                      toMap(
                          Function.identity(),
                          resourceInHomeFolder ->
                              targetResources.stream()
                                  .filter(resource -> resource.isDescendantOf(resourceInHomeFolder))
                                  .collect(Collectors.toSet())));

          // tombstone them
          for (Resource resourceInHomeFolder : descendantsByResourceInHome.keySet()) {
            resourceService.tombstoneResource(
                resourceInHomeFolder.getResourceId(), resourceInHomeFolder.getCreatorUserId());
          }

          return targetResources;
        });

    // non target resources
    resourceSeeder.createResources();

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(() ->
            resourceRepository.loadAll(
                resourceIsTombstoned(), EntityLoadStrategy.ofIncludingTombstoned()));

    // Then
    assertThat(retrievedResources).containsExactlyInAnyOrderElementsOf(tombstonedResources);
  }

  @Test
  void finds_all_files_with_a_given_media_type() {
    // Given
    // a media (MIME) type
    final String targetMediaType = GenerationContext.ofDefault().faker().file().mimeType();

    // files with the given media type
    final Set<Resource> filesWithTargetMediaType =
        resourceSeeder.createResources(
            ResourceModel.newBuilder()
                .data(ctx ->
                    ResourceData.of(
                        ctx.faker().lorem().maxLengthSentence(100).getBytes(StandardCharsets.UTF_8),
                        targetMediaType))
                .build());

    // other resources
    final Set<Resource> otherResources = resourceSeeder.createResources();

    // target resources
    final Set<Resource> targetResources =
        Stream.of(
                filesWithTargetMediaType,
                otherResources.stream()
                    .filter(r -> Objects.equals(r.getMediaType(), targetMediaType))
                    .collect(Collectors.toSet()))
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourceMediaTypeIs(targetMediaType)));

    // Then
    assertThat(retrievedResources).containsExactlyInAnyOrderElementsOf(targetResources);
  }

  @Test
  void finds_all_resources_with_a_given_name() {
    // Given
    // a substring
    final String substring = GenerationContext.ofDefault().faker().text().text(1, 10);

    // a target resource name containing the substring
    final ResourceName resourceName =
        ResourceName.of(
            TestUtils.insertSubstring(
                ResourceModel.getDefaultName().generate(GenerationContext.ofDefault()).getText(),
                substring,
                GenerationContext.ofDefault()));

    // a resource with a name containing the substring
    final Resource targetResource =
        resourceSeeder.createResource(ResourceModel.newBuilder().name(resourceName).build());

    // resources with a name not containing the substring
    resourceSeeder.createResource(
        ResourceModel.newBuilder()
            .name(ctx ->
                ResourceName.of(
                    Pattern.compile(Pattern.quote(substring))
                        .matcher(ResourceModel.getDefaultName().generate(ctx).getText())
                        .replaceAll("")))
            .build());

    // When
    final Optional<Resource> retrievedResource =
        txUtils.runInNewTransaction(() -> resourceRepository.loadBy(resourceNameIs(resourceName)));

    // Then
    assertThat(retrievedResource).contains(targetResource);
  }

  @Test
  void finds_all_resources_with_name_containing_a_substring() {
    // Given
    // a substring
    final String substring = GenerationContext.ofDefault().faker().text().text(1, 10);

    // resources with name containing the substring
    final Set<Resource> targetResources =
        resourceSeeder.createResources(
            ResourceModel.newBuilder()
                .name(ctx ->
                    ResourceName.of(
                        TestUtils.insertSubstringWithRandomCapitalization(
                            ResourceModel.getDefaultName().generate(ctx).getText(),
                            substring,
                            ctx)))
                .build());

    // resources with name not containing the substring (case-insensitively)
    resourceSeeder.createResource(
        ResourceModel.newBuilder()
            .name(ctx ->
                ResourceName.of(
                    Pattern.compile(Pattern.quote(substring), Pattern.CASE_INSENSITIVE)
                        .matcher(ResourceModel.getDefaultName().generate(ctx).getText())
                        .replaceAll("")))
            .build());

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourceNameContains(substring)));

    // Then
    assertThat(retrievedResources).containsExactlyInAnyOrderElementsOf(targetResources);
  }

  @Test
  void finds_all_resources_in_a_path() {
    // Given
    // a parent folder
    final Resource parentFolder = resourceSeeder.createResource(ResourceModel.ofFolder());

    // children resources
    final Set<Resource> childrenResources = resourceSeeder.createChildrenResources(parentFolder);

    // other resources
    resourceSeeder.createResources(parentFolder.getAssignment());

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourcePathIs(parentFolder.getFullPath())));

    // Then
    assertThat(retrievedResources).containsExactlyInAnyOrderElementsOf(childrenResources);
  }

  @Test
  void finds_all_resources_with_full_path_from_a_set() {
    // Given
    // target resources
    final Set<Resource> targetResources = resourceSeeder.createResources();

    // non target resources
    resourceSeeder.createResources();

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(() ->
            resourceRepository.loadAll(
                resourceFullPathIsIn(
                    targetResources.stream()
                        .map(Resource::getFullPath)
                        .collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedResources).containsExactlyInAnyOrderElementsOf(targetResources);
  }

  @Test
  void finds_all_resources_created_after_or_at_a_cutoff() {
    // Given
    // a cutoff
    final Instant cutoff = InstantUtils.randomInPast();

    // an assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(AssignmentModel.ofActive(), TimeRange.ofBefore(cutoff));

    // resources created after or at the cutoff
    final Set<Resource> targetResources =
        resourceSeeder.createResources(assignment, TimeRange.ofAfterOrAt(cutoff));

    // resources created before the cutoff
    resourceSeeder.createResources(assignment, TimeRange.of(assignment.getCreatedAt(), cutoff));

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourceIsCreatedAfterOrAt(cutoff)));

    // Then
    assertThat(retrievedResources).containsExactlyInAnyOrderElementsOf(targetResources);
  }

  @Test
  void finds_all_resources_created_before_a_cutoff() {
    // Given
    // a cutoff
    final Instant cutoff = InstantUtils.randomInPast();

    // an assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(AssignmentModel.ofActive(), TimeRange.ofBefore(cutoff));

    // resources created before the cutoff
    final Set<Resource> targetResources =
        resourceSeeder.createResources(assignment, TimeRange.of(assignment.getCreatedAt(), cutoff));

    // resources created after or at the cutoff
    resourceSeeder.createResources(assignment, TimeRange.ofAfterOrAt(cutoff));

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourceIsCreatedBefore(cutoff)));

    // Then
    assertThat(retrievedResources.stream().filter(Resource::isUserCreated))
        .containsExactlyInAnyOrderElementsOf(targetResources);

    assertThat(retrievedResources).hasSize(targetResources.size() + SYSTEM_CREATED_FOLDERS_COUNT);
  }

  @Test
  void finds_all_root_resources() {
    // Given
    // multiple assignments
    final int assignmentsCount = 5;
    assignmentSeeder.createAssignments(assignmentsCount);

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(() -> resourceRepository.loadAll(resourceRootStateIs(true)));

    // Then
    assertThat(retrievedResources).hasSize(assignmentsCount);
  }

  @Disabled("Flaky test: it seems to fail randomly")
  @Test
  void finds_all_resources_with_labels_or_their_descendants_assigned() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // labels that should match
    final Set<Label> targetLabels = new HashSet<>();
    labels.forEach(label -> {
      if (targetLabels.stream().anyMatch(label::isDescendantOf)
          || GenerationContext.flipDefaultCoin()) {
        targetLabels.add(label);
      }
    });

    // the root labels of the target label hierarchies
    final Set<Label> targetRootLabels =
        targetLabels.stream()
            .filter(targetLabel -> targetLabel.getParent() == null)
            .collect(Collectors.toSet());

    // an assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // resources with some of the target labels assigned
    final Set<Resource> targetResources = resourceSeeder.createResources(assignment, targetLabels);

    // labels that should not match
    final Set<Label> nonTargetLabels =
        labels.stream().filter(label -> !targetLabels.contains(label)).collect(Collectors.toSet());

    // resources with some of the non-target labels assigned
    resourceSeeder.createResources(assignment, nonTargetLabels);

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(() ->
            resourceRepository.loadAll(
                resourceHasLabelInHierarchyOfLabelWithIdIn(
                    targetRootLabels.stream().map(Label::getLabelId).collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedResources).containsExactlyInAnyOrderElementsOf(targetResources);
  }

  @Test
  void finds_all_descendant_resources_of_a_given_one() {
    // Given
    // a simple hierarchy
    final Resource grandparent = resourceSeeder.createResource(ResourceModel.ofFolder());
    final Resource parent = resourceSeeder.createResource(grandparent, ResourceModel.ofFolder());
    final Resource folder = resourceSeeder.createResource(parent, ResourceModel.ofFolder());
    final Resource child = resourceSeeder.createResource(folder, ResourceModel.ofFolder());
    final Resource grandchild = resourceSeeder.createResource(child);

    // other resources
    resourceSeeder.createResources(grandparent.getAssignment());

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourceIsDescendantOf(parent)));

    // Then
    assertThat(retrievedResources)
        .containsExactlyInAnyOrderElementsOf(Set.of(folder, child, grandchild));
  }

  @Test
  void finds_all_descendant_resources_of_a_given_one_or_the_folder_itself() {
    // Given
    // a simple hierarchy
    final Resource grandparent = resourceSeeder.createResource(ResourceModel.ofFolder());
    final Resource parent = resourceSeeder.createResource(grandparent, ResourceModel.ofFolder());
    final Resource folder = resourceSeeder.createResource(parent, ResourceModel.ofFolder());
    final Resource child = resourceSeeder.createResource(folder, ResourceModel.ofFolder());
    final Resource grandchild = resourceSeeder.createResource(child);

    // other resources
    resourceSeeder.createResources(grandparent.getAssignment());

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourceIsDescendantOfOrEqualTo(resourceIs(parent))));

    // Then
    assertThat(retrievedResources)
        .containsExactlyInAnyOrderElementsOf(Set.of(parent, folder, child, grandchild));
  }

  @Test
  void finds_all_ancestor_resources_of_a_given_one() {
    // Given
    // a simple hierarchy
    final Resource grandparent = resourceSeeder.createResource(ResourceModel.ofFolder());
    final Resource parent = resourceSeeder.createResource(grandparent, ResourceModel.ofFolder());
    final Resource folder = resourceSeeder.createResource(parent, ResourceModel.ofFolder());
    final Resource child = resourceSeeder.createResource(folder, ResourceModel.ofFolder());
    resourceSeeder.createResource(child);

    // other resources
    resourceSeeder.createResources(grandparent.getAssignment());

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(() -> resourceRepository.loadAll(resourceIsAncestorOf(child)));

    // Then
    assertThat(retrievedResources.stream().filter(Resource::isUserCreated))
        .containsExactlyInAnyOrderElementsOf(Set.of(grandparent, parent, folder));

    assertThat(retrievedResources).hasSize(3 + 2); // (grandparent, parent, folder) + (Home, Root)
  }

  @Test
  void finds_all_ancestor_resources_of_a_given_one_or_the_resource_itself() {
    // Given
    // a simple hierarchy
    final Resource grandparent = resourceSeeder.createResource(ResourceModel.ofFolder());
    final Resource parent = resourceSeeder.createResource(grandparent, ResourceModel.ofFolder());
    final Resource folder = resourceSeeder.createResource(parent, ResourceModel.ofFolder());
    final Resource child = resourceSeeder.createResource(folder, ResourceModel.ofFolder());
    resourceSeeder.createResource(child);

    // other resources
    resourceSeeder.createResources(grandparent.getAssignment());

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourceIsAncestorOfOrEqualTo(resourceIs(child))));

    // Then
    assertThat(retrievedResources.stream().filter(Resource::isUserCreated))
        .containsExactlyInAnyOrderElementsOf(Set.of(grandparent, parent, folder, child));

    assertThat(retrievedResources)
        .hasSize(4 + 2); // (grandparent, parent, folder, child) + (Home, Root)
  }

  @Test
  void finds_all_resources_with_a_given_parent() {
    // Given
    // a parent folder
    final Resource parent = resourceSeeder.createResource(ResourceModel.ofFolder());

    // children resources
    final Set<Resource> targetResources = resourceSeeder.createChildrenResources(parent);

    // other resources
    resourceSeeder.createResources(parent.getAssignment());

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourceParentFolderHasId(parent.getResourceId())));

    // Then
    assertThat(retrievedResources).containsExactlyInAnyOrderElementsOf(targetResources);
  }

  @Test
  void finds_all_resources_of_an_assignment() {
    // Given
    // a target assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // resources in the assignment
    final Set<Resource> targetResources = resourceSeeder.createResources(assignment);

    // non target resources
    resourceSeeder.createResources();

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourceAssignmentIs(assignment)));

    // Then
    assertThat(retrievedResources.stream().filter(Resource::isUserCreated))
        .containsExactlyInAnyOrderElementsOf(targetResources);

    assertThat(retrievedResources).hasSize(targetResources.size() + SYSTEM_CREATED_FOLDERS_COUNT);
  }

  @Test
  void finds_all_resources_of_a_student() {
    // Given
    // a student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    final Set<Resource> targetResources = new HashSet<>();

    // multiple space memberships as a candidate
    final Set<SpaceMember> candidates =
        spaceMemberSeeder.createSpaceMembers(student, SpaceMemberModel.ofCandidate());

    // ... for each membership as a candidate
    for (SpaceMember candidate : candidates) {
      // create a team
      final Team team =
          teamSeeder.createTeam(candidate, TeamModel.ofVerified(), TeamMemberModel.ofDefault());

      // its assignment
      final Assignment assignment =
          assignmentSeeder.createAssignment(team, AssignmentModel.ofActive());

      // resources by the student
      targetResources.addAll(resourceSeeder.createResources(assignment, candidate));

      // other resources by the space organizer
      resourceSeeder.createResources(assignment, assignment.getSpace().getOrganizer());
    }

    // multiple space memberships as an advisor
    final Set<SpaceMember> advisors =
        spaceMemberSeeder.createSpaceMembers(student, SpaceMemberModel.ofAvailableAdvisor());

    // ... for each membership as an advisor
    for (SpaceMember advisor : advisors) {
      // create an assignment
      final Assignment assignment =
          assignmentSeeder.createAssignment(advisor.getSpace(), AssignmentModel.ofActive());

      // ... in which they are advising
      assignmentService.addAdvisorToAssignment(
          new AdvisorAssignmentCommand(assignment.getAssignmentId(), advisor.getSpaceMemberId()));

      // add resources by the advisor
      targetResources.addAll(resourceSeeder.createResources(assignment, advisor));

      // other resources by the space organizer
      resourceSeeder.createResources(assignment, assignment.getSpace().getOrganizer());
    }

    // other resources
    resourceSeeder.createResources();

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(
            () -> resourceRepository.loadAll(resourceIsCreatedBy(student.getUserId())));

    // Then
    assertThat(retrievedResources.stream().filter(Resource::isUserCreated))
        .containsExactlyInAnyOrderElementsOf(targetResources);

    assertThat(retrievedResources).hasSize(targetResources.size());
  }

  @Test
  void finds_all_resources_in_spaces_where_a_student_is_a_member() {
    // Given
    // a student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // spaces
    final Set<Space> spaces = spaceSeeder.createSpaces(SpaceModel.ofJoinable());

    // ... where the student is a member
    spaceMemberSeeder.createSpaceMembers(spaces, student);

    // assignments in the spaces
    final Set<Assignment> assignments =
        spaces.stream()
            .map(space -> assignmentSeeder.createAssignments(space, AssignmentModel.ofActive()))
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // resources in the assignments
    final Set<Resource> targetResources =
        resourceSeeder.createResources(assignments).values().stream()
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // non target resources
    resourceSeeder.createResources();

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(() ->
            resourceRepository.loadAll(userIsMemberOfTheSpaceOfTheResource(student.getUserId())));

    // Then
    assertThat(retrievedResources.stream().filter(Resource::isUserCreated))
        .containsExactlyInAnyOrderElementsOf(targetResources);

    assertThat(retrievedResources)
        .hasSize(targetResources.size() + SYSTEM_CREATED_FOLDERS_COUNT * assignments.size());
  }

  @Test
  void finds_all_resources_in_spaces_where_a_professor_is_the_organizer() {
    // Given
    // a professor
    final User professor = userSeeder.createUser(UserModel.ofVerifiedProfessor());

    // spaces
    final Set<Space> spaces = spaceSeeder.createSpaces(professor);

    // assignments in the spaces
    final Set<Assignment> assignments =
        spaces.stream()
            .map(space -> assignmentSeeder.createAssignments(space, AssignmentModel.ofActive()))
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // resources in the assignments
    final Set<Resource> targetResources =
        resourceSeeder.createResources(assignments).values().stream()
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // add non target resources
    resourceSeeder.createResources();

    // When
    final Set<Resource> retrievedResources =
        txUtils.runInNewTransaction(() ->
            resourceRepository.loadAll(
                userIsOrganizerOfTheSpaceOfTheResource(professor.getUserId())));

    // Then
    assertThat(retrievedResources.stream().filter(Resource::isUserCreated))
        .containsExactlyInAnyOrderElementsOf(targetResources);

    assertThat(retrievedResources)
        .hasSize(targetResources.size() + SYSTEM_CREATED_FOLDERS_COUNT * assignments.size());
  }
}
