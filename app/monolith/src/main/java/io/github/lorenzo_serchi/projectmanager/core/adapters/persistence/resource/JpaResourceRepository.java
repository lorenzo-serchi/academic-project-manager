/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resource;

import static java.util.Collections.emptyMap;
import static java.util.stream.Collectors.toMap;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsNotTombstoned;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification.resourceDbIdIsIn;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.time.Clock;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.UnhandledOptionalFieldException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.AbstractTreeNode_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodeName_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label.JpaLabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.FileDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.ResourceQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource.ResourceLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceData_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceLabelAssignment.ResourceLabelAssignmentId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;

@TransactionScoped
public class JpaResourceRepository
    extends JpaAbstractRepository<Resource, ResourceIdExt, ResourceLoadableField>
    implements ResourceRepository, ResourceQueryRepository {

  private final Clock clock;
  private final JpaResourceSpecificationMapper specificationMapper;
  private final JpaResourceSortRuleMapper sortRuleMapper;
  private final JpaResourceProjectionBundle defaultProjectionBundle;
  private final JpaLabelRepository jpaLabelRepository;

  @Inject
  public JpaResourceRepository(
      @Nonnull Clock clock,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaResourceSpecificationMapper specificationMapper,
      @Nonnull JpaResourceSortRuleMapper sortRuleMapper,
      @Nonnull JpaResourceProjectionBundle defaultProjectionBundle,
      @Nonnull JpaLabelRepository jpaLabelRepository) {
    super(
        Resource.class,
        ResourceSpecification::resourceIdIs,
        ResourceSpecification::resourceIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.clock = clock;
    this.jpaLabelRepository = jpaLabelRepository;
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
  }

  // TODO [portability] replace this with SeaweedFS
  // FIXME [deletion] handle tombstoned
  @Override
  public Optional<FileDto> downloadById(@Nonnull ResourceIdExt fileId) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<FileDto> cq = cb.createQuery(FileDto.class);
    final Root<Resource> resource = cq.from(Resource.class);
    cq.select(
            cb.construct(
                FileDto.class,
                resource.get(Resource_.name).get(DefaultTreeNodeName_.nameText),
                // FIXME [performance] stream instead
                resource.get(Resource_.data).get(ResourceData_.bytes),
                resource.get(Resource_.data).get(ResourceData_.size),
                resource.get(Resource_.data).get(ResourceData_.mediaType)))
        .where(
            cb.and(
                cb.equal(resource.get(Resource_.resourceId), fileId),
                cb.isFalse(resource.get(Resource_.folder))));
    FileDto file = null;
    try {
      file = em.createQuery(cq).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(file);
  }

  @Override
  public @Nonnull Map<Long, CursoredPage<ResourceEntityDto>> findAllChildrenGroupedByParent(
      @Nonnull Specification<Resource> parentSpecification,
      @Nonnull List<ResourceSortRule> childrenSortRules,
      int limitPerPage) {
    return doFindAllChildrenGroupedByParentMatching(
            parentSpecification, childrenSortRules, limitPerPage)
        .entrySet()
        .stream()
        .collect(
            toMap(
                Entry::getKey,
                e ->
                    CursoredPage.mappingFrom(
                        e.getValue(), ResourceEntityDtoPartial::toSummaryDto)));
  }

  @Override
  public @Nonnull CursoredPage<ResourceEntityDto> findAll(@Nonnull ResourceListQuery query) {
    final OptionalFieldsJob<ResourceListOptionalField> optionalFieldsJob =
        OptionalFieldsJob.from(query)
            .setPrecedence(ResourceListOptionalField.ANCESTORS, ResourceListOptionalField.CHILDREN)
            .build();

    // fetch the page of resources with a partial projection
    final CursoredPage<ResourceEntityDtoPartial> partialResourcesPage =
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            optionalFieldsJob,
            Resource.class);

    // fetch missing data
    final Set<Long> resourceIds = partialResourcesPage.getFieldSet(ResourceEntityDtoPartial::id);
    Map<Long, CursoredPage<LabelEntityDto>> labelsMap = null;
    Map<Long, CursoredPage<ResourceEntityDtoPartial>> ancestorsMap = null;
    Map<Long, CursoredPage<ResourceEntityDtoPartial>> childrenMap = null;
    for (ResourceListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
      switch (fieldToInclude) {
        case LABELS ->
            labelsMap =
                jpaLabelRepository.findAllGroupedByEntity(
                    Resource.class,
                    resourceIds,
                    (resource, ctx) -> {
                      final Join<Resource, ResourceLabelAssignment> labelAssignments =
                          ctx.join(resource, Resource_.labelAssignments);
                      return ctx.join(labelAssignments, ResourceLabelAssignment_.label);
                    },
                    labelIsNotTombstoned(),
                    query.labelsSortRules(),
                    query.labelsLimit());
        case ANCESTORS ->
            // FIXME [performance] no need to fetch an ancestor if it is already in
            //  partialResourcesPage
            ancestorsMap =
                doFindAllAncestorsGroupedByDescendantMatching(
                    resourceDbIdIsIn(resourceIds),
                    query.ancestorsSortRules(),
                    query.ancestorsLimit());
        case CHILDREN -> {
          // resources in current page
          final Set<Long> parentResourceIds = new HashSet<>(resourceIds);
          // ancestors
          if (optionalFieldsJob.isMissing(ResourceListOptionalField.ANCESTOR_CHILDREN)) {
            parentResourceIds.addAll(
                Objects.requireNonNull(ancestorsMap).values().stream()
                    .flatMap(CursoredPage::stream)
                    .map(ResourceEntityDtoPartial::id)
                    .toList());
            // root folders
            parentResourceIds.add(null);
          }
          childrenMap =
              !parentResourceIds.isEmpty()
                  ? doFindAllChildrenGroupedByParentMatching(
                      resourceDbIdIsIn(parentResourceIds),
                      query.childrenSortRules(),
                      query.childrenLimit())
                  : emptyMap();
        }
        case ANCESTOR_CHILDREN -> {
          // handled by CHILDREN case
        }
        default -> throw new UnhandledOptionalFieldException(fieldToInclude);
      }
    }

    // build complete page
    return toCompletePage(partialResourcesPage, labelsMap, childrenMap, ancestorsMap);
  }

  @Override
  protected @Nonnull EntityGraph<Resource> toEntityGraph(
      @Nonnull Set<ResourceLoadableField> fieldsToLoad) {
    final EntityGraph<Resource> graph = em.createEntityGraph(Resource.class);
    for (ResourceLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case CREATOR -> graph.addAttributeNode(Resource_.creator);
            case CREATOR_USER ->
                graph.addSubgraph(Resource_.creator).addAttributeNode(SpaceMember_.user);
            case PARENT_FOLDER -> graph.addAttributeNode(Resource_.parentFolder);
            case ASSIGNMENT -> graph.addAttributeNode(Resource_.assignment);
            case ASSIGNMENT_TASK ->
                graph.addSubgraph(Resource_.assignment).addAttributeNode(Assignment_.task);
            case ASSIGNMENT_SPACE ->
                graph.addSubgraph(Resource_.assignment).addAttributeNode(Assignment_.space);
            case SPACE -> graph.addAttributeNode(Resource_.space);
            case LABELS ->
                graph
                    .addElementSubgraph(Resource_.labelAssignments)
                    .addAttributeNode(ResourceLabelAssignment_.label);
          };
    }
    return graph;
  }

  private @Nonnull CursoredPage<ResourceEntityDto> toCompletePage(
      @Nonnull CursoredPage<ResourceEntityDtoPartial> partialResourcesPage,
      @Nullable Map<Long, CursoredPage<LabelEntityDto>> allLabels,
      @Nullable Map<Long, CursoredPage<ResourceEntityDtoPartial>> allChildren,
      @Nullable Map<Long, CursoredPage<ResourceEntityDtoPartial>> allAncestors) {
    return CursoredPage.mappingFrom(
        partialResourcesPage,
        partialResource ->
            partialResource
                .toCompleteDtoBuilder()
                .creator(
                    partialResource.creator() != null
                        ? partialResource
                            .creator()
                            .toCompleteDtoBuilder()
                            .user(
                                Objects.requireNonNull(partialResource.creator().user())
                                    .toSummaryDto())
                            .build()
                        : null)
                .assignmentId(partialResource.assignmentId())
                .assignmentScore(partialResource.assignmentScore())
                .taskTitle(partialResource.taskTitle())
                .labels(allLabels != null ? allLabels.get(partialResource.id()) : null)
                .children(
                    allChildren != null
                        ? toCompletePage(allChildren.get(partialResource.id()), null, null, null)
                        : null)
                .parentFolderId(partialResource.parentFolderId())
                .ancestors(
                    allAncestors != null
                        ? toCompletePage(allAncestors.get(partialResource.id()), null, null, null)
                        : null)
                .build());
  }

  // FIXME [deletion] exclude tombstoned
  private @Nonnull Map<Long, CursoredPage<ResourceEntityDtoPartial>>
      doFindAllAncestorsGroupedByDescendantMatching(
          @Nonnull Specification<Resource> descendantSpecification,
          @Nonnull List<ResourceSortRule> ancestorsSortRules,
          long limitPerPage) {
    return jpaUtils.findAllGroupedBy(
        (descendant, ancestor, ctx) ->
            jpaUtils.isDescendantOf(
                descendant.get(AbstractTreeNode_.fullPath),
                ancestor.get(AbstractTreeNode_.fullPath)),
        descendantSpecification,
        null,
        specificationMapper,
        ancestorsSortRules,
        sortRuleMapper,
        defaultProjectionBundle,
        () -> new ResourceCursor(clock.instant()),
        limitPerPage,
        Resource.class);
  }

  // FIXME [deletion] exclude tombstoned
  private @Nonnull Map<Long, CursoredPage<ResourceEntityDtoPartial>>
      doFindAllChildrenGroupedByParentMatching(
          @Nonnull Specification<Resource> parentSpecification,
          @Nonnull List<ResourceSortRule> childrenSortRules,
          long limitPerPage) {
    return jpaUtils.findAllGroupedBy(
        (parent, child, ctx) ->
            child.get(Resource_.parentFolder).equalTo(parent.get(AbstractBaseEntity_.id)),
        parentSpecification,
        null,
        specificationMapper,
        childrenSortRules,
        sortRuleMapper,
        defaultProjectionBundle,
        () -> new ResourceCursor(clock.instant()),
        limitPerPage,
        Resource.class);
  }

  @Override
  public void addResourceLabelAssignment(
      @Nonnull ResourceLabelAssignment resourceLabelAssignment, int labelsLimit) {
    em.persist(resourceLabelAssignment);
    final int affectedCount =
        em.createQuery(
                """
                UPDATE Resource r
                SET r.labelsCount = r.labelsCount + 1
                WHERE r.labelsCount + 1 <= :labelsLimit
                """)
            .setParameter("labelsLimit", labelsLimit)
            .executeUpdate();
    if (affectedCount == 0) {
      throw ResourceException.ofLabelsLimitReached(labelsLimit);
    }
  }

  @Override
  public void removeResourceLabelAssignment(@Nonnull Resource resource, @Nonnull Label label) {
    final int affectedCount =
        em.createQuery(
                "DELETE FROM ResourceLabelAssignment a WHERE a.id = :resourceLabelAssignmentId")
            .setParameter(
                "resourceLabelAssignmentId",
                new ResourceLabelAssignmentId(resource.getIdNonNull(), label.getIdNonNull()))
            .executeUpdate();
    if (affectedCount > 0) {
      em.createQuery("UPDATE Resource r SET r.labelsCount = r.labelsCount - 1").executeUpdate();
    }
  }

  @Override
  public void increaseResourceCommentsCount(@Nonnull Resource resource, int commentsLimit) {
    final int affectedCount =
        em.createQuery(
                """
                UPDATE Resource r
                SET r.commentsCount = r.commentsCount + 1
                WHERE r.commentsCount + 1 <= :commentsLimit
                """)
            .setParameter("commentsLimit", commentsLimit)
            .executeUpdate();
    if (affectedCount == 0) {
      throw ResourceException.ofCommentsLimitReached(commentsLimit);
    }
  }

  @Override
  public void decreaseResourceCommentsCount(@Nonnull Resource resource) {
    em.createQuery("UPDATE Resource r SET r.commentsCount = r.commentsCount - 1").executeUpdate();
  }
}
