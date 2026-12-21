/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment;

import static org.assertj.core.api.Assertions.assertThat;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentDbIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentHasHonorsStatus;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsActive;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsArchived;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsPublished;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsTombstoned;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentScoreIsGreaterThanOrEqualTo;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentScoreIsLessThan;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentTaskHasLabels;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentTeamIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.spaceOfAssignmentHasIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.userIsAdvising;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.usersAreAssignedCandidates;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AdvisorAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.util.persistence.JpaRepositoryIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TaskModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AssignmentSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TaskSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TeamSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class JpaAssignmentRepositoryIT extends JpaRepositoryIT {

  // TODO [test] write tests for AssignmentSpecification.ByLastActiveBefore and
  //  AssignmentSpecification.ByLastActiveAfterOrAt

  @Inject TransactionUtils txUtils;
  @Inject AssignmentSeeder assignmentSeeder;
  @Inject SpaceSeeder spaceSeeder;
  @Inject SpaceMemberSeeder spaceMemberSeeder;
  @Inject TaskSeeder taskSeeder;
  @Inject TeamSeeder teamSeeder;
  @Inject LabelSeeder labelSeeder;
  @Inject AssignmentService assignmentService;

  // SUT
  @Inject JpaAssignmentRepository assignmentRepository;

  @Test
  void finds_all_assignments_with_id_from_a_set() {
    // Given
    // target assignments
    final Set<Assignment> targetAssignments = assignmentSeeder.createAssignments();

    // non target assignments
    assignmentSeeder.createAssignments();

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() ->
            assignmentRepository.loadAll(
                assignmentIdIsIn(
                    targetAssignments.stream()
                        .map(Assignment::getAssignmentId)
                        .collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(targetAssignments);
  }

  @Test
  void finds_all_assignments_with_database_id_from_a_set() {
    // Given
    // target assignments
    final Set<Assignment> targetAssignments = assignmentSeeder.createAssignments();

    // non target assignments
    assignmentSeeder.createAssignments();

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() ->
            assignmentRepository.loadAll(
                assignmentDbIdIsIn(
                    targetAssignments.stream()
                        .map(AbstractBaseEntity::getIdNonNull)
                        .collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(targetAssignments);
  }

  @Test
  void finds_all_tombstoned_assignments() {
    // Given
    // tombstoned assignments
    final Set<Assignment> tombstonedAssignments =
        txUtils.runInNewTransaction(() -> {
          final Set<Assignment> targetAssignments = assignmentSeeder.createAssignments();
          for (Assignment targetAssignment : targetAssignments) {
            targetAssignment.tombstone(FakeInstant.NOW);
          }
          return targetAssignments;
        });

    // non-tombstoned assignments
    assignmentSeeder.createAssignments();

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() ->
            assignmentRepository.loadAll(
                assignmentIsTombstoned(), EntityLoadStrategy.ofIncludingTombstoned()));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(tombstonedAssignments);
  }

  @Test
  void finds_all_active_assignments() {
    // Given
    // active assignments
    final Set<Assignment> activeAssignments =
        assignmentSeeder.createAssignments(AssignmentModel.ofActive());

    // archived assignments
    assignmentSeeder.createAssignments(AssignmentModel.ofArchived());

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() -> assignmentRepository.loadAll(assignmentIsActive()));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(activeAssignments);
  }

  @Test
  void finds_all_archived_assignments() {
    // Given
    // archived assignments
    final Set<Assignment> archivedAssignments =
        assignmentSeeder.createAssignments(AssignmentModel.ofArchived());

    // active assignments
    assignmentSeeder.createAssignments(AssignmentModel.ofActive());

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() -> assignmentRepository.loadAll(assignmentIsArchived()));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(archivedAssignments);
  }

  @Test
  void finds_all_published_assignments() {
    // Given
    // published assignments
    final Set<Assignment> publishedAssignments =
        assignmentSeeder.createAssignments(AssignmentModel.ofPublished());

    // unpublished assignments
    assignmentSeeder.createAssignments(AssignmentModel.ofUnpublished());

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() -> assignmentRepository.loadAll(assignmentIsPublished()));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(publishedAssignments);
  }

  @Test
  void finds_all_assignments_created_after_or_at_a_cutoff() {
    // Given
    // a cutoff
    final Instant cutoff = InstantUtils.randomInPast();

    // assignments created after or at the cutoff
    final Set<Assignment> targetAssignments =
        assignmentSeeder.createAssignments(TimeRange.ofAfterOrAt(cutoff));

    // assignments created before the cutoff
    assignmentSeeder.createAssignments(TimeRange.ofBefore(cutoff));

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(
            () -> assignmentRepository.loadAll(assignmentIsCreatedAfterOrAt(cutoff)));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(targetAssignments);
  }

  @Test
  void finds_all_assignments_created_before_a_cutoff() {
    // Given
    // a cutoff
    final Instant cutoff = InstantUtils.randomInPast();

    // assignments created before the cutoff
    final Set<Assignment> targetAssignments =
        assignmentSeeder.createAssignments(TimeRange.ofBefore(cutoff));

    // assignments created after or at the cutoff
    assignmentSeeder.createAssignments(TimeRange.ofAfterOrAt(cutoff));

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(
            () -> assignmentRepository.loadAll(assignmentIsCreatedBefore(cutoff)));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(targetAssignments);
  }

  @Test
  void finds_all_assignments_with_score_value_gte_a_given_one() {
    // Given
    // a score
    final AssignmentScore cutoffScore =
        ModelGenerator.fromModel(AssignmentModel.ofDefault()).generateField(AssignmentModel::score);

    // assignments with a score value gte the given one
    final Set<Assignment> targetAssignments =
        assignmentSeeder.createAssignments(
            AssignmentModel.newBuilder()
                .archived(true)
                .score(ctx ->
                    AssignmentScore.of(
                            BigDecimal.valueOf(
                                ctx.faker()
                                    .number()
                                    .numberBetween(
                                        cutoffScore.getValue().intValue(),
                                        AssignmentScore.MAX_SCORE_VALUE + 1)))
                        .build())
                .build());

    // assignments with a score value lt the given one
    assignmentSeeder.createAssignments(
        AssignmentModel.newBuilder()
            .archived(true)
            .score(ctx ->
                AssignmentScore.of(
                        BigDecimal.valueOf(
                            ctx.faker()
                                .number()
                                .numberBetween(
                                    AssignmentScore.MIN_SCORE_VALUE,
                                    cutoffScore.getValue().intValue())))
                    .build())
            .build());

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() ->
            assignmentRepository.loadAll(
                assignmentScoreIsGreaterThanOrEqualTo(cutoffScore.getValue())));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(targetAssignments);
  }

  @Test
  void finds_all_assignments_with_score_value_lt_a_given_one() {
    // Given
    // a score
    final AssignmentScore cutoffScore =
        ModelGenerator.fromModel(AssignmentModel.ofDefault()).generateField(AssignmentModel::score);

    // assignments with a score value lt the given one
    final Set<Assignment> targetAssignments =
        assignmentSeeder.createAssignments(
            AssignmentModel.newBuilder()
                .archived(true)
                .score(ctx ->
                    AssignmentScore.of(
                            BigDecimal.valueOf(
                                ctx.faker()
                                    .number()
                                    .numberBetween(
                                        AssignmentScore.MIN_SCORE_VALUE,
                                        cutoffScore.getValue().intValue())))
                        .build())
                .build());

    // assignments with a score value gte the given one
    assignmentSeeder.createAssignments(
        AssignmentModel.newBuilder()
            .archived(true)
            .score(ctx ->
                AssignmentScore.of(
                        BigDecimal.valueOf(
                            ctx.faker()
                                .number()
                                .numberBetween(
                                    cutoffScore.getValue().intValue(),
                                    AssignmentScore.MAX_SCORE_VALUE + 1)))
                    .build())
            .build());

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(
            () -> assignmentRepository.loadAll(assignmentScoreIsLessThan(cutoffScore.getValue())));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(targetAssignments);
  }

  @Test
  void finds_all_assignments_with_honors() {
    // Given
    // assignments with honors
    final Set<Assignment> assignmentsWithHonors =
        assignmentSeeder.createAssignments(AssignmentModel.ofHonors());

    // assignments that are not yet graded or are without honors
    assignmentSeeder.createAssignments(AssignmentModel.ofActive());
    assignmentSeeder.createAssignments(AssignmentModel.ofNoHonors());

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(
            () -> assignmentRepository.loadAll(assignmentHasHonorsStatus(true)));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(assignmentsWithHonors);
  }

  @Test
  void finds_all_assignments_where_a_user_is_advising() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // an advisor in the space
    final int advisoriesCount = 5;
    final SpaceMember advisor =
        spaceMemberSeeder.createSpaceMember(
            space,
            SpaceMemberModel.newBuilder()
                .role(SpaceRole.ADVISOR)
                .activeAdvisoriesLimit(2 * advisoriesCount)
                .build());

    // assignments in the space where the advisor is advising
    final Set<Assignment> targetAssignments =
        assignmentSeeder.createAssignments(space, AssignmentModel.ofActive(), advisoriesCount);
    for (Assignment assignment : targetAssignments) {
      assignmentService.addAdvisorToAssignment(
          new AdvisorAssignmentCommand(assignment.getAssignmentId(), advisor.getSpaceMemberId()));
    }

    // assignments in the space where the advisor is not advising
    assignmentSeeder.createAssignments(space);

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(
            () -> assignmentRepository.loadAll(userIsAdvising(advisor.getUserId())));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(targetAssignments);
  }

  @Test
  void finds_all_assignments_where_a_user_is_a_team_leader() {
    // Given
    // team leaders
    final Set<SpaceMember> teamLeaders =
        spaceMemberSeeder.createSpaceMembers(SpaceMemberModel.ofCandidate());

    // their verified teams
    final Set<Team> teams = teamSeeder.createTeamsFromLeaders(teamLeaders, TeamModel.ofVerified());

    // assignments where the user is participating
    final Set<Assignment> targetAssignments = assignmentSeeder.createAssignments(teams);

    // assignments where the user is not participating
    assignmentSeeder.createAssignments();

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() ->
            assignmentRepository.loadAll(
                usersAreAssignedCandidates(
                    teamLeaders.stream().map(SpaceMember::getUserId).collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(targetAssignments);
  }

  @Test
  void finds_the_assignment_where_a_team_is_assigned() {
    // Given
    // a team
    final Team team = teamSeeder.createTeam(TeamModel.ofVerified());

    // its assignment
    final Assignment targetAssignment = assignmentSeeder.createAssignment(team);

    // other assignments
    assignmentSeeder.createAssignments(team.getSpace());
    assignmentSeeder.createAssignments();

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() -> assignmentRepository.loadAll(assignmentTeamIs(team)));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(Set.of(targetAssignment));
  }

  @Test
  void finds_an_assignment_where_labels_are_assigned_to_its_task() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // a task with some labels assigned
    final Task task = taskSeeder.createTask(space.getOrganizer(), TaskModel.ofNotDrafted(), labels);

    // its assignment
    final Assignment targetAssignment = assignmentSeeder.createAssignment(task);

    // other assignments
    assignmentSeeder.createAssignments(task.getSpace());
    assignmentSeeder.createAssignments();

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() ->
            assignmentRepository.loadAll(
                assignmentTaskHasLabels(
                    task.getLabels().stream().map(Label::getLabelId).collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(Set.of(targetAssignment));
  }

  @Test
  void finds_all_assignments_in_a_space() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // assignment in the space
    final Set<Assignment> targetAssignments = assignmentSeeder.createAssignments(space);

    // assignments not in the space
    assignmentSeeder.createAssignments();

    // When
    final Set<Assignment> retrievedAssignments =
        txUtils.runInNewTransaction(() ->
            assignmentRepository.loadAll(spaceOfAssignmentHasIdIn(Set.of(space.getSpaceId()))));

    // Then
    assertThat(retrievedAssignments).containsExactlyInAnyOrderElementsOf(targetAssignments);
  }
}
