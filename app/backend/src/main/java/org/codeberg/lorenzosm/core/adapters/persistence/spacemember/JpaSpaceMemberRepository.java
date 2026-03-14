/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.spacemember;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberCursor;
import org.codeberg.lorenzosm.core.application.services.spacemember.internal.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.core.application.services.spacemember.internal.SpaceMemberQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@TransactionScoped
public class JpaSpaceMemberRepository extends JpaBaseRepository<SpaceMember, SpaceMemberCursor>
    implements SpaceMemberRepository, SpaceMemberQueryRepository {

  private final SpaceMemberProjector projector;

  @Inject
  public JpaSpaceMemberRepository(
      @Nonnull JpaSpaceMemberSpecificationMapper specificationMapper,
      @Nonnull JpaSpaceMemberSortRuleMapper sortRuleMapper,
      @Nonnull SpaceMemberProjector projector,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig repositoryConfig) {
    super(specificationMapper, sortRuleMapper, SpaceMember.class, em, repositoryConfig);
    this.projector = projector;
  }

  @Override
  public Optional<SpaceMember> findById(
      @Nonnull SpaceMemberId id, @Nonnull EntityLoadStrategy<SpaceMember> loadStrategy) {
    final TypedQuery<SpaceMember> q =
        em.createQuery("""
                SELECT sm
                FROM SpaceMember sm
                WHERE sm.spaceMemberId = :spaceMemberId
                """, SpaceMember.class)
            .setParameter("spaceMemberId", id);
    SpaceMember spaceMember = null;
    try {
      spaceMember = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(spaceMember);
  }

  // TODO: [test] write a test
  @Override
  public @Nonnull Set<SpaceMember> findByUserIdsInSpaceOfTask(
      @Nonnull Set<UserId> userIds,
      @Nonnull TaskId taskId,
      @Nonnull EntityLoadStrategy<SpaceMember> loadStrategy) {
    if (userIds.isEmpty()) {
      return emptySet();
    }
    final TypedQuery<SpaceMember> q =
        em.createQuery("""
                SELECT sm
                FROM SpaceMember sm JOIN sm.user u
                WHERE u.userId IN :userIds AND sm.space IN (
                  SELECT DISTINCT s
                  FROM Task t JOIN t.space s
                  WHERE t.taskId = :taskId
                )
                """, SpaceMember.class)
            .setParameter("userIds", userIds)
            .setParameter("taskId", taskId);
    final Set<SpaceMember> spaceMembers =
        super.applyLoadStrategy(q, loadStrategy).getResultStream().collect(Collectors.toSet());
    if (spaceMembers.size() != userIds.size()) {
      throw new SpaceMemberNotFoundException();
    }
    return spaceMembers;
  }

  // TODO: [test] check how this handles nulls
  public @Nonnull Set<SpaceMember> findAdvisorsOfAssignment(
      @Nonnull AssignmentId assignmentId, @Nonnull EntityLoadStrategy<SpaceMember> loadStrategy) {
    final TypedQuery<SpaceMember> q =
        em.createQuery("""
                SELECT advisor
                FROM Assignment a LEFT JOIN a.advisors advisor
                WHERE a.assignmentId = :assignmentId
                """, SpaceMember.class)
            .setParameter("assignmentId", assignmentId);
    return super.applyLoadStrategy(q, loadStrategy).getResultStream().collect(Collectors.toSet());
  }

  @Override
  public Optional<SpaceMember> findByUserIdInSpace(
      @Nonnull UserId userId,
      @Nonnull SpaceId spaceId,
      @Nonnull EntityLoadStrategy<SpaceMember> loadStrategy) {
    final TypedQuery<SpaceMember> q =
        em.createQuery("""
                SELECT sm
                FROM SpaceMember sm JOIN sm.space s
                WHERE sm.userId = :userId
                  AND s.spaceId = :spaceId
                """, SpaceMember.class)
            .setParameter("userId", userId)
            .setParameter("spaceId", spaceId);
    SpaceMember spaceMember = null;
    try {
      spaceMember = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(spaceMember);
  }

  @Override
  public Optional<SpaceMember> findOrganizerForSpace(
      @Nonnull SpaceId spaceId, @Nonnull EntityLoadStrategy<SpaceMember> loadStrategy) {
    final TypedQuery<SpaceMember> q =
        em.createQuery("""
                SELECT sm
                FROM SpaceMember sm JOIN sm.space s
                WHERE sm.role = :role
                  AND s.spaceId = :spaceId
                """, SpaceMember.class)
            .setParameter("role", SpaceRole.ORGANIZER)
            .setParameter("spaceId", spaceId);
    SpaceMember organizer = null;
    try {
      organizer = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(organizer);
  }

  @Override
  public boolean isMemberOfSpace(@Nonnull UserId userId, @Nonnull SpaceId spaceId) {
    return em.createQuery("""
            SELECT COUNT(sm)
            FROM SpaceMember sm JOIN sm.space s
            WHERE sm.userId = :userId
              AND s.spaceId = :spaceId
            """, Long.class)
        .setParameter("userId", userId)
        .setParameter("spaceId", spaceId)
        .getSingleResult()
        > 0;
  }

  // FIXME: remove (unused)
  @Override
  public long getSpaceMembersCount(@Nonnull SpaceId spaceId) {
    return em.createQuery("""
            SELECT COUNT(sm)
            FROM SpaceMember sm RIGHT JOIN Space s
            WHERE s.spaceId=:spaceId
            """, Long.class)
        .getSingleResult();
  }

  @Override
  public @Nonnull CursoredPage<SpaceMemberEntityDto> findAll(
      @Nonnull Query<SpaceMember, SpaceMemberCursor> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    final CriteriaQuery<SpaceMemberEntityDto> cq = cb.createQuery(SpaceMemberEntityDto.class);

    final Root<SpaceMember> spaceMember = cq.from(SpaceMember.class);
    cq.select(projector.project(spaceMember, cb));

    return super.findAll(
        spaceMember,
        query,
        cq,
        sm -> new SpaceMemberCursor(sm.id(), sm.user().lastName(), sm.joinedAt()));
  }
}
