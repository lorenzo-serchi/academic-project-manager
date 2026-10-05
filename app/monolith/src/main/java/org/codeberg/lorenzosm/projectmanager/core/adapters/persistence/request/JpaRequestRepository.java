/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.request;

import static java.util.Collections.emptyMap;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.requestIdIs;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Subgraph;
import jakarta.transaction.TransactionScoped;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.query.JpaQuery;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.request.projectors.JpaRequestProjectionBundle;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.RequestQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.request.RequestEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest.AssignmentProgressReviewRequestLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.AssignmentProgressReviewRequest_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request.RequestLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TaskAssignmentRequest.TaskAssignmentRequestLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TaskAssignmentRequest_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamJoinRequest.TeamJoinRequestLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamJoinRequest_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamVerificationRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamVerificationRequest.TeamVerificationRequestLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamVerificationRequest_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember_;

@TransactionScoped
public class JpaRequestRepository
    extends JpaAbstractRepository<Request, RequestIdExt, RequestLoadableField>
    implements RequestRepository, RequestQueryRepository {

  private final JpaRequestSpecificationMapper specificationMapper;
  private final JpaRequestSortRuleMapper sortRuleMapper;
  private final JpaRequestProjectionBundle defaultProjectionBundle;

  @Inject
  public JpaRequestRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaRequestSpecificationMapper specificationMapper,
      @Nonnull JpaRequestSortRuleMapper sortRuleMapper,
      @Nonnull JpaRequestProjectionBundle defaultProjectionBundle) {
    super(
        Request.class,
        RequestSpecification::requestIdIs,
        // TODO [deletion] use tombstoned specification
        null,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
  }

  @Override
  public Optional<Request> loadById(
      @Nonnull RequestIdExt requestId,
      @Nonnull EntityLoadStrategy<RequestLoadableField> loadStrategy,
      @Nonnull Map<RequestType, Set<? extends EntityLoadableField>> additionalFieldsToLoad) {
    return jpaUtils.loadBy(
        Request.class,
        requestIdIs(requestId),
        specificationMapper,
        loadStrategy,
        null,
        fieldsToLoad -> toEntityGraph(fieldsToLoad, additionalFieldsToLoad));
  }

  @Override
  public @Nonnull CursoredPage<RequestEntityDto> findAll(@Nonnull RequestListQuery query) {
    return JpaQuery.from(Request.class, em)
        .projectFromRoot((request, ctx) -> defaultProjectionBundle.project(request, query, ctx))
        .filteringBy(
            (entity, cb, ctx) ->
                specificationMapper.toCriteriaPredicate(query.filters(), entity, cb, ctx))
        .sortingBy(
            (entity, ctx) ->
                sortRuleMapper.toJpaSortRules(
                    query.cursor(), query.cursorDirection(), query.sortRules(), entity, ctx))
        .setMaxResults(query.limit())
        .getCursoredPage(
            defaultProjectionBundle.getEntityDtoExtractor(),
            defaultProjectionBundle.getCursorExtractor());
  }

  private @Nonnull EntityGraph<Request> toEntityGraph(
      @Nonnull Set<RequestLoadableField> fieldsToLoad,
      @Nonnull Map<RequestType, Set<? extends EntityLoadableField>> additionalFieldsToLoadMap) {
    final EntityGraph<Request> graph = em.createEntityGraph(Request.class);
    // base fields
    for (RequestLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case REQUESTER -> graph.addAttributeNode(Request_.requester);
            case REQUESTER_USER ->
                graph.addSubgraph(Request_.requester).addAttributeNode(SpaceMember_.user);
            case REVIEWER -> graph.addAttributeNode(Request_.reviewer);
            case REVIEWER_USER ->
                graph.addSubgraph(Request_.reviewer).addAttributeNode(SpaceMember_.user);
            case SPACE -> graph.addAttributeNode(Request_.space);
          };
    }
    // subtype fields
    for (Entry<RequestType, Set<? extends EntityLoadableField>> additionalFieldsToLoad :
        additionalFieldsToLoadMap.entrySet()) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (additionalFieldsToLoad.getKey()) {
            case ASSIGNMENT_PROGRESS_REVIEW -> {
              addAssignmentProgressReviewRequestLoadableFields(
                  graph,
                  (Set<AssignmentProgressReviewRequestLoadableField>)
                      additionalFieldsToLoad.getValue());
              yield 0;
            }
            case TEAM_JOIN -> {
              addTeamJoinRequestLoadableFields(
                  graph, (Set<TeamJoinRequestLoadableField>) additionalFieldsToLoad.getValue());
              yield 0;
            }
            case TASK_ASSIGNMENT -> {
              addTaskAssignmentRequestLoadableFields(
                  graph,
                  (Set<TaskAssignmentRequestLoadableField>) additionalFieldsToLoad.getValue());
              yield 0;
            }
            case TEAM_VERIFICATION -> {
              addTeamVerificationRequestLoadableFields(
                  graph,
                  (Set<TeamVerificationRequestLoadableField>) additionalFieldsToLoad.getValue());
              yield 0;
            }
          };
    }
    return graph;
  }

  private void addAssignmentProgressReviewRequestLoadableFields(
      @Nonnull EntityGraph<Request> graph,
      @Nonnull Set<AssignmentProgressReviewRequestLoadableField> fieldsToLoad) {
    final Subgraph<AssignmentProgressReviewRequest> subGraph =
        graph.addTreatedSubgraph(AssignmentProgressReviewRequest.class);
    for (AssignmentProgressReviewRequestLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case ASSIGNMENT_TASK ->
                subGraph
                    .addSubgraph(AssignmentProgressReviewRequest_.assignment)
                    .addAttributeNode(Assignment_.task);
            case PROGRESS_REVIEW ->
                subGraph.addAttributeNode(AssignmentProgressReviewRequest_.progressReview);
          };
    }
  }

  private void addTeamJoinRequestLoadableFields(
      @Nonnull EntityGraph<Request> graph,
      @Nonnull Set<TeamJoinRequestLoadableField> fieldsToLoad) {
    final Subgraph<TeamJoinRequest> subGraph = graph.addTreatedSubgraph(TeamJoinRequest.class);
    for (TeamJoinRequestLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case TEAM -> subGraph.addAttributeNode(TeamJoinRequest_.team);
          };
    }
  }

  private void addTaskAssignmentRequestLoadableFields(
      @Nonnull EntityGraph<Request> graph,
      @Nonnull Set<TaskAssignmentRequestLoadableField> fieldsToLoad) {
    final Subgraph<TaskAssignmentRequest> subGraph =
        graph.addTreatedSubgraph(TaskAssignmentRequest.class);
    for (TaskAssignmentRequestLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case TEAM -> subGraph.addAttributeNode(TaskAssignmentRequest_.team);
            case TASK -> subGraph.addAttributeNode(TaskAssignmentRequest_.task);
            case ASSIGNMENT -> subGraph.addAttributeNode(TaskAssignmentRequest_.assignment);
          };
    }
  }

  private void addTeamVerificationRequestLoadableFields(
      @Nonnull EntityGraph<Request> graph,
      @Nonnull Set<TeamVerificationRequestLoadableField> fieldsToLoad) {
    final Subgraph<TeamVerificationRequest> subGraph =
        graph.addTreatedSubgraph(TeamVerificationRequest.class);
    for (TeamVerificationRequestLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case TEAM -> subGraph.addAttributeNode(TeamVerificationRequest_.team);
          };
    }
  }

  @Override
  protected @Nonnull EntityGraph<Request> toEntityGraph(
      @Nonnull Set<RequestLoadableField> fieldsToLoad) {
    return toEntityGraph(fieldsToLoad, emptyMap());
  }
}
