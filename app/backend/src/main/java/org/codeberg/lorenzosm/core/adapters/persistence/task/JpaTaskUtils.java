/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.task;

import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.userIsAdvisor;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.userIsAssignedCandidate;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.adapters.persistence.assignment.AssignmentEntityDtoPartial;
import org.codeberg.lorenzosm.core.adapters.persistence.assignment.AssignmentProjector;
import org.codeberg.lorenzosm.core.adapters.persistence.label.LabelEntityDtoPartial;
import org.codeberg.lorenzosm.core.adapters.persistence.label.LabelProjector;
import org.codeberg.lorenzosm.core.adapters.persistence.team.JpaTeamRepository.TeamEntityDtoPartial;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserUtils;
import org.codeberg.lorenzosm.core.application.services.assignment.internal.AssignmentEntityDto;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.application.services.team.internal.TeamEntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class JpaTaskUtils {

  private static final String ASSIGNMENT_ALIAS = "assignment";
  private static final String LABEL_ALIAS = "label";
  private static final String TASK_DB_ID_ALIAS = "task-id";
  private final AssignmentProjector assignmentProjector;
  private final LabelProjector labelProjector;
  private final JpaUserUtils userUtils;
  private final JpaTaskSpecificationMapper taskSpecificationMapper;

  public JpaTaskUtils(
      @Nonnull AssignmentProjector assignmentProjector,
      @Nonnull LabelProjector labelProjector,
      @Nonnull JpaUserUtils userUtils,
      @Nonnull JpaTaskSpecificationMapper taskSpecificationMapper) {
    this.assignmentProjector = assignmentProjector;
    this.labelProjector = labelProjector;
    this.userUtils = userUtils;
    this.taskSpecificationMapper = taskSpecificationMapper;
  }

  public @Nonnull Subquery<Task> getTasksWhereUserIsAdvisor(
      @Nonnull UserId userId, @Nonnull CriteriaQuery<?> cq, @Nonnull CriteriaBuilder cb) {
    final Subquery<Task> sq = cq.subquery(Task.class);
    final Root<Task> task = sq.from(Task.class);
    final Predicate userIsAdvisorOfTask =
        taskSpecificationMapper.toJpa(userIsAdvisor(userId)).toCriteriaPredicate(task, cq, cb);

    return sq.select(task).where(userIsAdvisorOfTask);
  }

  public @Nonnull Subquery<Task> getTasksWhereUserIsTeamMember(
      @Nonnull UserId userId, @Nonnull CriteriaQuery<?> cq, @Nonnull CriteriaBuilder cb) {
    final Subquery<Task> sq = cq.subquery(Task.class);
    final Root<Task> task = sq.from(Task.class);
    final Predicate userIsTeamMember =
        taskSpecificationMapper
            .toJpa(userIsAssignedCandidate(userId))
            .toCriteriaPredicate(task, cq, cb);

    return sq.select(task).where(userIsTeamMember);
  }

  /**
   * Finds all the assignments for the given assignment ids. Fetches leader user information in a
   * separate query.
   *
   * @return Map with the task's PK as the key, and assignment as the value.
   */
  public @Nonnull Map<Long, AssignmentEntityDto> getTaskAssignments(
      @Nonnull Set<Long> assignmentIds, @Nonnull EntityManager em) {
    // fetch the (assignment, task-db-id) tuples using a partial projection (don't fetch team leader
    // info)
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Tuple> cq = cb.createTupleQuery();
    final Root<Assignment> assignment = cq.from(Assignment.class);
    final List<Tuple> rows =
        em.createQuery(
                cq.select(
                        cb.tuple(
                            assignmentProjector.project(assignment, cb).alias(ASSIGNMENT_ALIAS),
                            assignment
                                .join(Assignment_.task)
                                .get(AbstractBaseEntity_.id)
                                .alias(TASK_DB_ID_ALIAS)))
                    .where(assignment.get(AbstractBaseEntity_.id).in(assignmentIds)))
            .getResultList();

    // collect the partial assignments in a map keyed by the task DB id
    final Map<Long, AssignmentEntityDtoPartial> assignmentsPartial = new HashMap<>();
    for (Tuple tuple : rows) {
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
    final Map<UserId, UserEntityDto> leaderUsers = userUtils.getUsers(leaderUserIds, em);

    // build the map with complete assignment information (includes leader user info)
    return assignmentsPartial.entrySet().stream()
        .collect(
            Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                  final AssignmentEntityDtoPartial assignmentPartial = entry.getValue();
                  final UserId leaderUserId = assignmentPartial.assignedTeam().leaderUserId();
                  final TeamEntityDtoPartial teamEntityDtoPartial =
                      assignmentPartial.assignedTeam();
                  return new AssignmentEntityDto(
                      assignmentPartial.id(),
                      assignmentPartial.assignmentId(),
                      assignmentPartial.taskTitle(),
                      new TeamEntityDto(
                          teamEntityDtoPartial.id(),
                          teamEntityDtoPartial.teamId(),
                          leaderUsers.get(leaderUserId),
                          teamEntityDtoPartial.membersCount(),
                          teamEntityDtoPartial.verified(),
                          teamEntityDtoPartial.discoverable(),
                          teamEntityDtoPartial.createdAt(),
                          teamEntityDtoPartial.lastActiveAt()),
                      assignmentPartial.progress(),
                      assignmentPartial.score(),
                      assignmentPartial.published(),
                      assignmentPartial.lastActiveAt(),
                      null);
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
                            labelProjector.project(task.join(Task_.labels), cb).alias(LABEL_ALIAS),
                            task.get(AbstractBaseEntity_.id).alias(TASK_DB_ID_ALIAS)))
                    .distinct(true)
                    .where(task.get(AbstractBaseEntity_.id).in(taskIds)))
            .getResultList();

    // collect the labels in a map keyed by the task DB id
    final Map<Long, Set<LabelEntityDto>> labels = new HashMap<>();
    for (Tuple tuple : rows) {
      final Long taskId = tuple.get(TASK_DB_ID_ALIAS, Long.class);
      final LabelEntityDtoPartial labelPartial =
          tuple.get(LABEL_ALIAS, LabelEntityDtoPartial.class);
      final LabelEntityDto label =
          new LabelEntityDto(
              labelPartial.id(),
              labelPartial.labelId(),
              labelPartial.name(),
              labelPartial.description(),
              labelPartial.color(),
              labelPartial.childrenCount(),
              labelPartial.parentLabelId(),
              null);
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
}
