/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.task;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.adapters.persistence.label.LabelProjector;
import org.codeberg.lorenzosm.core.adapters.persistence.team.JpaTeamRepository.TeamEntityDtoPartial;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserUtils;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.application.services.task.internal.AssignmentEntityDto;
import org.codeberg.lorenzosm.core.application.services.team.internal.TeamEntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.task.Assignment;
import org.codeberg.lorenzosm.core.domain.model.task.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.task.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.task.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class JpaTaskUtils {

  private static final String ASSIGNMENT_ALIAS = "task-assignment";
  private static final String TASK_DB_ID_ALIAS = "task-db-id";
  private final AssignmentProjector assignmentProjector;
  private final LabelProjector labelProjector;
  private final JpaUserUtils userUtils;

  public JpaTaskUtils(
      @Nonnull AssignmentProjector assignmentProjector,
      @Nonnull LabelProjector labelProjector,
      @Nonnull JpaUserUtils userUtils) {
    this.assignmentProjector = assignmentProjector;
    this.labelProjector = labelProjector;
    this.userUtils = userUtils;
  }

  /**
   * Finds all the assignments for the given assignment ids. Fetches leader user information in a
   * separate query.
   *
   * @return Map with the task's PK as the key, and assignment as the value.
   */
  public @Nonnull Map<Long, AssignmentEntityDto> getTaskAssignments(
      @Nonnull Set<Long> assignmentIds, @Nonnull EntityManager em) {
    // fetch the (assignment, task-db-id) tuples using a partial projection (don't fetch team leader info)
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Tuple> cq = cb.createTupleQuery();
    final Root<Assignment> assignment = cq.from(Assignment.class);
    final List<Tuple> rows =
        em.createQuery(
                cq.select(
                        cb.tuple(
                                assignmentProjector.project(assignment, cb).alias(ASSIGNMENT_ALIAS),
                                assignment.join(Assignment_.task).get(AbstractBaseEntity_.id))
                            .alias(TASK_DB_ID_ALIAS))
                    .where(assignment.get(AbstractBaseEntity_.id).in(assignmentIds)))
            .getResultList();

    // collect the partial assignments in a map keyed by the task DB id
    final Map<Long, AssignmentEntityDtoPartial> assignmentsPartial = new HashMap<>();
    for (Tuple tuple : rows) {
      // FIXME: this is not type-safe
      final Long taskId = tuple.get(TASK_DB_ID_ALIAS, Long.class);
      final AssignmentEntityDtoPartial a =
          tuple.get(ASSIGNMENT_ALIAS, AssignmentEntityDtoPartial.class);
      assignmentsPartial.put(taskId, a);
    }

    // fetch the user information for the leader of each assignment
    final Set<UserId> leaderUserIds =
        assignmentsPartial.values().stream()
            .map(AssignmentEntityDtoPartial::assignedTeam)
            .map(TeamEntityDtoPartial::leaderUserId)
            .collect(Collectors.toSet());
    final Map<Long, UserEntityDto> leaderUsers = userUtils.getUsers(leaderUserIds);

    // build the map with complete assignment information (includes leader user info)
    return assignmentsPartial.entrySet().stream()
        .collect(Collectors.toMap(Map.Entry::getKey, entry -> {
          final Long leaderUserId = entry.getKey();
          final AssignmentEntityDtoPartial assignmentPartial = entry.getValue();
          final TeamEntityDtoPartial teamEntityDtoPartial = assignmentPartial.assignedTeam;
          return new AssignmentEntityDto(
              assignmentPartial.id,
              new TeamEntityDto(
                  teamEntityDtoPartial.id(),
                  teamEntityDtoPartial.teamId(),
                  leaderUsers.get(leaderUserId),
                  teamEntityDtoPartial.membersCount(),
                  teamEntityDtoPartial.verified(),
                  teamEntityDtoPartial.discoverable(),
                  teamEntityDtoPartial.createdAt()),
              assignmentPartial.progress,
              assignmentPartial.score,
              assignmentPartial.published,
              assignmentPartial.lastActiveAt);
        }));
  }

  /** Finds all the labels for the given task ids. */
  public @Nonnull Map<Long, Set<LabelEntityDto>> getTaskLabels(
      @Nonnull Set<Long> taskIds, @Nonnull EntityManager em) {
    // fetch the (label, task-db-id) tuples
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Tuple> cq = cb.createTupleQuery();
    final Root<Task> task = cq.from(Task.class);
    task.join(Task_.labels);
    final List<Tuple> rows =
        em.createQuery(
                cq.select(
                        cb.tuple(
                            labelProjector.project(task.join(Task_.labels), cb).alias("label"),
                            task.get(AbstractBaseEntity_.id).alias("taskId")))
                    .distinct(true)
                    .where(task.get(AbstractBaseEntity_.id).in(taskIds)))
            .getResultList();

    // collect the labels in a map keyed by the task DB id
    final Map<Long, Set<LabelEntityDto>> labels = new HashMap<>();
    for (Tuple tuple : rows) {
      final Long taskId = tuple.get("taskId", Long.class);
      final LabelEntityDto label = tuple.get("label", LabelEntityDto.class);
      labels.compute(
          taskId,
          (ignored, labelSet) -> {
            if (labelSet == null) {
              return new HashSet<>(Set.of(label));
            } else {
              labelSet.add(label);
              return labelSet;
            }
          });
    }
    return labels;
  }

  /**
   * A partial assignment projection with basic fields and a partial team projection.
   *
   * @see TeamEntityDtoPartial
   */
  record AssignmentEntityDtoPartial(
      Long id,
      TeamEntityDtoPartial assignedTeam,
      AssignmentProgress progress,
      AssignmentScore score,
      Boolean published,
      Instant lastActiveAt
  ) {}
}
