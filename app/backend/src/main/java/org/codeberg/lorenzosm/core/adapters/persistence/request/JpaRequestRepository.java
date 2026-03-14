/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.adapters.persistence.request.projectors.RequestProjector;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestCursor;
import org.codeberg.lorenzosm.core.application.services.request.internal.RequestQueryRepository;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.RequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.request.AssignmentProgressReviewRequest;
import org.codeberg.lorenzosm.core.domain.model.request.AssignmentProgressReviewRequest_;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.core.domain.model.request.RequestStatus;
import org.codeberg.lorenzosm.core.domain.model.request.Request_;
import org.codeberg.lorenzosm.core.domain.model.request.TaskAssignmentRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TaskAssignmentRequest_;
import org.codeberg.lorenzosm.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TeamJoinRequest_;
import org.codeberg.lorenzosm.core.domain.model.request.TeamVerificationRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TeamVerificationRequest_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

@TransactionScoped
public class JpaRequestRepository extends JpaBaseRepository<Request, RequestCursor>
    implements RequestRepository, RequestQueryRepository {

  private final RequestProjector requestProjector;

  @Inject
  JpaRequestRepository(
      @Nullable JpaRequestSpecificationMapper specificationMapper,
      @Nullable JpaRequestSortRuleMapper sortRuleMapper,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull RequestProjector requestProjector) {
    super(specificationMapper, sortRuleMapper, Request.class, em, config);
    this.requestProjector = requestProjector;
  }

  @Override
  public <T extends Request> Optional<T> findById(
      @Nonnull Class<T> requestClazz,
      @Nonnull RequestId requestId,
      @Nonnull EntityLoadStrategy<T> loadStrategy) {
    final TypedQuery<T> q =
        em.createQuery("""
                    SELECT r
                    FROM Request r
                    WHERE r.requestId = :requestId
                    """,
                requestClazz)
            .setParameter("requestId", requestId);
    T request = null;
    try {
      request = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(request);
  }

  @Override
  public boolean isPendingTeamVerificationRequest(@Nonnull TeamId teamId) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
    final Root<TeamVerificationRequest> request = cq.from(TeamVerificationRequest.class);
    final Predicate uniquenessPredicate =
        cb.equal(request.get(TeamVerificationRequest_.teamId), teamId);
    return isPendingRequest(request, uniquenessPredicate, cq, cb);
  }

  @Override
  public boolean isPendingTaskAssignmentRequest(@Nonnull TeamId teamId) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
    final Root<TaskAssignmentRequest> request = cq.from(TaskAssignmentRequest.class);
    final Predicate uniquenessPredicate =
        cb.equal(request.get(TaskAssignmentRequest_.teamId), teamId);
    return isPendingRequest(request, uniquenessPredicate, cq, cb);
  }

  @Override
  public boolean isPendingTeamJoinRequest(
      @Nonnull TeamId teamId, @Nonnull SpaceMemberId requesterId) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
    final Root<TeamJoinRequest> request = cq.from(TeamJoinRequest.class);
    final Predicate uniquenessPredicate =
        cb.and(
            cb.equal(request.get(TeamJoinRequest_.teamId), teamId),
            cb.equal(
                request.join(Request_.requester).get(SpaceMember_.spaceMemberId), requesterId));
    return isPendingRequest(request, uniquenessPredicate, cq, cb);
  }

  @Override
  public boolean isPendingAssignmentProgressReviewRequest(@Nonnull AssignmentId assignmentId) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Long> cq = cb.createQuery(Long.class);
    final Root<AssignmentProgressReviewRequest> request =
        cq.from(AssignmentProgressReviewRequest.class);
    final Predicate uniquenessPredicate =
        cb.equal(request.get(AssignmentProgressReviewRequest_.assignmentId), assignmentId);
    return isPendingRequest(request, uniquenessPredicate, cq, cb);
  }

  private <R extends Request> boolean isPendingRequest(
      @Nonnull Root<R> request,
      @Nonnull Predicate uniquenessPredicate,
      @Nonnull CriteriaQuery<Long> cq,
      @Nonnull CriteriaBuilder cb) {
    return em.createQuery(
                cq.select(cb.count(request))
                    .where(
                        cb.and(
                            cb.equal(request.get(Request_.status), RequestStatus.PENDING),
                            uniquenessPredicate)))
            .getSingleResult()
        > 0;
  }

  @Override
  public @Nonnull CursoredPage<RequestEntityDto> findAll(
      @Nonnull Query<Request, RequestCursor> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<Tuple> cq = cb.createTupleQuery();

    final Root<Request> r = cq.from(Request.class);

    cq.select(cb.tuple(requestProjector.project(r, cb)));

    final CursoredPage<Tuple> page = super.findAll(r, query, cq, RequestProjector::extractCursor);

    final List<RequestEntityDto> requests = new ArrayList<>();
    for (Tuple tuple : page.getData()) {
      requests.add(requestProjector.fromTuple(tuple));
    }

    return CursoredPage.<RequestEntityDto>newBuilder()
        .data(requests)
        .nextCursor(page.nextCursor())
        .build();
  }
}
