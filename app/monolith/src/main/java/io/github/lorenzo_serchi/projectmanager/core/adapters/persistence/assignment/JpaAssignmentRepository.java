/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment;

import static java.util.stream.Collectors.toMap;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentDbIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsNotTombstoned;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Join;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.UnhandledOptionalFieldException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.query.JpaQuery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label.JpaLabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.SpaceMemberEntityDtoPartial;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task.JpaTaskSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.team.TeamEntityDtoPartial;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.JpaUserRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.AssignmentQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.AssignmentEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.UserEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment.AssignmentLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentAdvisory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentAdvisory_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class JpaAssignmentRepository
    extends JpaAbstractRepository<Assignment, AssignmentIdExt, AssignmentLoadableField>
    implements AssignmentRepository, AssignmentQueryRepository {

  private static final String TASK_DB_ID_ALIAS = "task_db";
  private static final String ASSIGNMENT_ALIAS = "assignment";
  private final JpaAssignmentSpecificationMapper specificationMapper;
  private final JpaAssignmentSortRuleMapper sortRuleMapper;
  private final JpaAssignmentProjectionBundle defaultProjectionBundle;
  private final JpaTaskSpecificationMapper jpaTaskSpecificationMapper;
  private final JpaUserRepository jpaUserRepository;
  private final JpaSpaceMemberRepository jpaSpaceMemberRepository;
  private final JpaLabelRepository jpaLabelRepository;

  @Inject
  public JpaAssignmentRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaAssignmentSpecificationMapper specificationMapper,
      @Nonnull JpaAssignmentSortRuleMapper sortRuleMapper,
      @Nonnull JpaAssignmentProjectionBundle defaultProjectionBundle,
      @Nonnull JpaTaskSpecificationMapper jpaTaskSpecificationMapper,
      @Nonnull JpaUserRepository jpaUserRepository,
      @Nonnull JpaSpaceMemberRepository jpaSpaceMemberRepository,
      @Nonnull JpaLabelRepository jpaLabelRepository) {
    super(
        Assignment.class,
        AssignmentSpecification::assignmentIdIs,
        AssignmentSpecification::assignmentIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
    this.jpaTaskSpecificationMapper = jpaTaskSpecificationMapper;
    this.jpaUserRepository = jpaUserRepository;
    this.jpaSpaceMemberRepository = jpaSpaceMemberRepository;
    this.jpaLabelRepository = jpaLabelRepository;
  }

  @Override
  public void addAdvisory(@Nonnull AssignmentAdvisory advisory, int advisorsLimit) {
    jpaUtils.add(advisory);
    final int affectedCount =
        em.createQuery(
                """
                UPDATE Assignment a
                SET a.advisorsCount = a.advisorsCount + 1
                WHERE a.advisorsCount + 1 <= :advisorsLimit
                """)
            .setParameter("advisorsLimit", advisorsLimit)
            .executeUpdate();
    if (affectedCount == 0) {
      throw AssignmentException.ofAdvisorsLimitReached(advisorsLimit);
    }
  }

  @Override
  public void removeAdvisory(@Nonnull Assignment assignment, @Nonnull SpaceMember advisor) {
    final int affectedCount =
        em.createQuery(
                """
                DELETE FROM AssignmentAdvisory adv
                WHERE adv.assignment = :assignment
                  AND adv.advisor = :advisor\
                """)
            .setParameter("assignment", assignment)
            .setParameter("advisor", advisor)
            .executeUpdate();
    if (affectedCount > 0) {
      em.createQuery("UPDATE Assignment a SET a.advisorsCount = a.advisorsCount - 1")
          .executeUpdate();
    }
  }

  @Override
  public @Nonnull CursoredPage<AssignmentEntityDto> findAll(@Nonnull AssignmentListQuery query) {
    final var optionalFieldsJob = OptionalFieldsJob.from(query).build();

    // fetch the page of assignments with a partial projection
    final CursoredPage<AssignmentEntityDtoPartial> assignmentsPartialPage =
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            optionalFieldsJob,
            Assignment.class);

    // fetch missing data
    final Set<Long> assignmentsDbIds =
        assignmentsPartialPage.getFieldSet(AssignmentEntityDtoPartial::id);
    Map<Long, CursoredPage<SpaceMemberEntityDtoPartial>> advisorsMap = null;
    Map<UserIdExt, UserEntityDto> leaderUsersMap = null;
    Map<Long, CursoredPage<LabelEntityDto>> assignmentLabelsMap = null;
    for (AssignmentListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
      switch (fieldToInclude) {
        case ADVISORS ->
            advisorsMap =
                jpaSpaceMemberRepository.findAllAdvisorsGroupedByAssignmentsMatching(
                    assignmentDbIdIsIn(assignmentsDbIds),
                    query.advisorsSortRules(),
                    query.advisorsFieldsToInclude(),
                    query.advisorsLimit());
        case TEAM ->
            leaderUsersMap =
                jpaUserRepository.findUsersMappedById(
                    assignmentsPartialPage
                        .getFieldStream(AssignmentEntityDtoPartial::team)
                        .filter(Objects::nonNull)
                        .map(TeamEntityDtoPartial::leaderUserId)
                        .collect(Collectors.toSet()));
        case LABELS ->
            assignmentLabelsMap =
                jpaLabelRepository.findAllGroupedByEntity(
                    Assignment.class,
                    assignmentsDbIds,
                    (assignment, ctx) -> {
                      final Join<Assignment, Task> assignmentTask =
                          ctx.join(assignment, Assignment_.task);
                      final Join<Task, TaskLabelAssignment> taskLabelAssignments =
                          ctx.join(assignmentTask, Task_.labelAssignments);
                      return ctx.join(taskLabelAssignments, TaskLabelAssignment_.label);
                    },
                    labelIsNotTombstoned(),
                    query.labelsSortRules(),
                    query.labelsLimit());
        default -> throw new UnhandledOptionalFieldException(fieldToInclude);
      }
    }

    // build the complete page
    return toCompletePage(assignmentsPartialPage, advisorsMap, leaderUsersMap, assignmentLabelsMap);
  }

  @Override
  protected @Nonnull EntityGraph<Assignment> toEntityGraph(
      @Nonnull Set<AssignmentLoadableField> fieldsToLoad) {
    final EntityGraph<Assignment> graph = em.createEntityGraph(Assignment.class);
    for (AssignmentLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case TEAM -> graph.addAttributeNode(Assignment_.team);
            case TASK_CREATOR ->
                graph.addSubgraph(Assignment_.task).addAttributeNode(Task_.creator);
            case ADVISORS ->
                graph
                    .addElementSubgraph(Assignment_.advisories)
                    .addAttributeNode(AssignmentAdvisory_.ADVISOR);
            case ADVISOR_USER ->
                graph
                    .addElementSubgraph(Assignment_.advisories)
                    .addSubgraph(AssignmentAdvisory_.advisor)
                    .addAttributeNode(SpaceMember_.user);
            case TASK -> graph.addAttributeNode(Assignment_.task);
            case SPACE -> graph.addAttributeNode(Assignment_.space);
          };
    }
    return graph;
  }

  private @Nonnull CursoredPage<AssignmentEntityDto> toCompletePage(
      @Nonnull CursoredPage<AssignmentEntityDtoPartial> partialAssignmentsPage,
      @Nullable Map<Long, CursoredPage<SpaceMemberEntityDtoPartial>> advisorsMap,
      @Nullable Map<UserIdExt, UserEntityDto> leaderUsersMap,
      @Nullable Map<Long, CursoredPage<LabelEntityDto>> assignmentLabelsMap) {
    return CursoredPage.mappingFrom(
        partialAssignmentsPage,
        partialAssignment ->
            partialAssignment
                .toCompleteDtoBuilder()
                .spaceId(partialAssignment.spaceId())
                .spaceName(partialAssignment.spaceName())
                .team(
                    partialAssignment.team() != null
                        ? partialAssignment
                            .team()
                            .toCompleteDtoBuilder(
                                Objects.requireNonNull(leaderUsersMap)
                                    .get(partialAssignment.team().leaderUserId()))
                            .build()
                        : null)
                .advisors(
                    advisorsMap != null
                        ? CursoredPage.mappingFrom(
                            advisorsMap.get(partialAssignment.id()),
                            advisorPartial ->
                                advisorPartial
                                    .toCompleteDtoBuilder()
                                    .user(
                                        Objects.requireNonNull(advisorPartial.user())
                                            .toSummaryDto())
                                    .build())
                        : null)
                .task(partialAssignment.task() != null ? partialAssignment.task() : null)
                .labels(
                    assignmentLabelsMap != null
                        ? assignmentLabelsMap.get(partialAssignment.id())
                        : null)
                .build());
  }

  public @Nonnull Map<Long, AssignmentEntityDto> findAssignmentsForTasksMatching(
      @Nonnull Specification<Task> taskSpecification) {
    return JpaQuery.from(Assignment.class, em)
        .project(
            (assignment, ctx) ->
                JpaBasicProjection.newBuilder()
                    .addSelection(
                        ctx.join(assignment, Assignment_.task)
                            .get(AbstractBaseEntity_.id)
                            .alias(TASK_DB_ID_ALIAS))
                    .addProjection(
                        defaultProjectionBundle.projectNonOptionalFields(assignment, ctx),
                        defaultProjectionBundle.getProjectionType(),
                        ASSIGNMENT_ALIAS)
                    .build())
        .filteringBy(
            (assignment, cb, ctx) ->
                jpaTaskSpecificationMapper.toCriteriaPredicate(
                    taskSpecification, ctx.join(assignment, Assignment_.task), cb, ctx))
        .getAllMappedBy(
            (proj, tuple) -> proj.get(TASK_DB_ID_ALIAS, Long.class, tuple),
            defaultProjectionBundle.getEntityDtoExtractor())
        .entrySet()
        .stream()
        .collect(toMap(Entry::getKey, e -> e.getValue().toSummaryDto()));
  }
}
