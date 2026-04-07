/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.assignment;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.adapters.persistence.task.JpaTaskUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.team.JpaTeamRepository.TeamEntityDtoPartial;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserUtils;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentCursor;
import org.codeberg.lorenzosm.core.application.services.assignment.internal.AssignmentEntityDto;
import org.codeberg.lorenzosm.core.application.services.assignment.internal.AssignmentQueryRepository;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.application.services.team.internal.TeamEntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class JpaAssignmentRepository extends JpaBaseRepository<Assignment, AssignmentCursor>
    implements AssignmentRepository, AssignmentQueryRepository {

  private final AssignmentProjector assignmentProjector;
  private final JpaUserUtils userUtils;
  private final JpaTaskUtils taskUtils;

  @Inject
  JpaAssignmentRepository(
      @Nullable JpaAssignmentSpecificationMapper specificationMapper,
      @Nullable JpaAssignmentSortRuleMapper sortRuleMapper,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull AssignmentProjector assignmentProjector,
      @Nonnull JpaUserUtils userUtils,
      @Nonnull JpaTaskUtils taskUtils) {
    super(specificationMapper, sortRuleMapper, Assignment.class, em, config);
    this.assignmentProjector = assignmentProjector;
    this.userUtils = userUtils;
    this.taskUtils = taskUtils;
  }

  @Override
  public Optional<Assignment> findById(
      @Nonnull AssignmentId assignmentId, @Nonnull EntityLoadStrategy<Assignment> loadStrategy) {
    final TypedQuery<Assignment> q =
        em.createQuery("""
                    SELECT a
                    FROM Assignment a
                    WHERE a.assignmentId = :assignmentId
                    """, Assignment.class)
            .setParameter("assignmentId", assignmentId);
    Assignment assignment = null;
    try {
      assignment = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(assignment);
  }

  @Override
  public boolean isAssignedCandidate(@Nonnull AssignmentId assignmentId, @Nonnull UserId userId) {
    return em.createQuery("""
                SELECT COUNT(tm)
                FROM Assignment a JOIN a.team t JOIN t.members tm
                WHERE a.assignmentId = :assignmentId
                  AND tm.userId = :userId
                """, Long.class)
        .setParameter("assignmentId", assignmentId)
        .setParameter("userId", userId)
        .getSingleResult()
        > 0;
  }

  @Override
  public boolean isAssignedAdvisor(@Nonnull AssignmentId assignmentId, @Nonnull UserId userId) {
    return em.createQuery(
            """
                SELECT COUNT(adv)
                FROM Assignment a JOIN a.advisors adv
                WHERE a.assignmentId =: assignmentId
                  AND adv.userId = :userId
                """, Long.class)
        .setParameter("assignmentId", assignmentId)
        .setParameter("userId", userId)
        .getSingleResult()
        > 0;
  }

  @Override
  public @Nonnull CursoredPage<AssignmentEntityDto> listAssignments(
      @Nonnull Query<Assignment, AssignmentCursor> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    // fetch the page of assignments with a partial projection
    final CriteriaQuery<AssignmentEntityDtoPartial> cq =
        cb.createQuery(AssignmentEntityDtoPartial.class);
    final Root<Assignment> assignment = cq.from(Assignment.class);
    cq.select(assignmentProjector.project(assignment, cb));
    final CursoredPage<AssignmentEntityDtoPartial> assignmentsPartial =
        super.findAll(
            assignment,
            query,
            cq,
            a ->
                new AssignmentCursor(
                    a.id(),
                    a.progress().getPercentage(),
                    a.createdAt(),
                    a.lastActiveAt(),
                    a.score().getValue()));

    // fetch the labels
    final Set<Long> taskIds =
        assignmentsPartial.getData().stream()
            .map(AssignmentEntityDtoPartial::id)
            .collect(Collectors.toSet());
    final Map<Long, Set<LabelEntityDto>> taskLabels = taskUtils.getTaskLabels(taskIds, em);

    // fetch the leader user information in another query
    final Set<UserId> leaderUserIds =
        assignmentsPartial.getData().stream()
            .map(AssignmentEntityDtoPartial::assignedTeam)
            .map(TeamEntityDtoPartial::leaderUserId)
            .collect(Collectors.toSet());
    final Map<UserId, UserEntityDto> leaderUsers = userUtils.getUsers(leaderUserIds, em);

    // build the complete page
    final List<AssignmentEntityDto> assignments = new ArrayList<>();
    for (AssignmentEntityDtoPartial assignmentPartial : assignmentsPartial.getData()) {
      final TeamEntityDtoPartial teamPartial = assignmentPartial.assignedTeam();
      final UserEntityDto leader = leaderUsers.get(teamPartial.leaderUserId());
      final Set<LabelEntityDto> labels = taskLabels.get(assignmentPartial.taskId());
      assignments.add(
          new AssignmentEntityDto(
              assignmentPartial.id(),
              assignmentPartial.assignmentId(),
              assignmentPartial.taskTitle(),
              new TeamEntityDto(
                  teamPartial.id(),
                  teamPartial.teamId(),
                  leader,
                  teamPartial.membersCount(),
                  teamPartial.verified(),
                  teamPartial.discoverable(),
                  teamPartial.createdAt(),
                  teamPartial.lastActiveAt()),
              assignmentPartial.progress(),
              assignmentPartial.score(),
              assignmentPartial.published(),
              assignmentPartial.lastActiveAt(),
              labels != null ? labels : emptySet()));
    }

    return CursoredPage.<AssignmentEntityDto>newBuilder()
        .data(assignments)
        .nextCursor(assignmentsPartial.nextCursor())
        .build();
  }
}
