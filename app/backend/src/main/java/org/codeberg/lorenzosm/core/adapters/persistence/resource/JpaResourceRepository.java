/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.resource;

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
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.adapters.persistence.spacemember.SpaceMemberProjector;
import org.codeberg.lorenzosm.core.adapters.persistence.task.JpaTaskUtils;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceCursor;
import org.codeberg.lorenzosm.core.application.dto.resource.out.FileDto;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.application.services.resource.internal.ResourceEntityDto;
import org.codeberg.lorenzosm.core.application.services.resource.internal.ResourceQueryRepository;
import org.codeberg.lorenzosm.core.application.services.spacemember.internal.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData_;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName_;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourcePath;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceRepository;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource_;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;

@Dependent
public class JpaResourceRepository extends JpaBaseRepository<Resource, ResourceCursor>
    implements ResourceRepository, ResourceQueryRepository {

  private final SpaceMemberProjector spaceMemberProjector;
  private final JpaTaskUtils taskUtils;

  @Inject
  public JpaResourceRepository(
      @Nonnull SpaceMemberProjector spaceMemberProjector,
      @Nonnull JpaResourceSpecificationMapper specificationMapper,
      @Nonnull JpaResourceSortRuleMapper sortRuleMapper,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaTaskUtils taskUtils) {
    super(specificationMapper, sortRuleMapper, Resource.class, em, config);
    this.spaceMemberProjector = spaceMemberProjector;
    this.taskUtils = taskUtils;
  }

  @Override
  public Optional<Resource> findById(
      @Nonnull ResourceId resourceId, @Nonnull EntityLoadStrategy<Resource> loadStrategy) {
    final TypedQuery<Resource> q =
        em.createQuery(
                """
                SELECT r
                FROM Resource r
                WHERE r.resourceId = :resourceId
                """,
                Resource.class)
            .setParameter("resourceId", resourceId);
    Resource resource = null;
    try {
      resource = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(resource);
  }

  @Override
  public Optional<FileDto> downloadById(@Nonnull ResourceId fileId) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<FileDto> cq = cb.createQuery(FileDto.class);
    final Root<Resource> resource = cq.from(Resource.class);
    cq.select(
            cb.construct(
                FileDto.class,
                resource.get(Resource_.name).get(ResourceName_.nameText),
                // FIXME: [performance] stream instead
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
  public @Nonnull CursoredPage<ResourceEntityDto> findAll(
      @Nonnull Query<Resource, ResourceCursor> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    final CriteriaQuery<ResourceEntityDtoPartial> cq =
        cb.createQuery(ResourceEntityDtoPartial.class);
    final Root<Resource> resource = cq.from(Resource.class);
    cq.select(
        cb.construct(
            ResourceEntityDtoPartial.class,
            resource.get(AbstractBaseEntity_.id),
            resource.get(Resource_.resourceId),
            resource.join(Resource_.assignment).get(Assignment_.assignmentId),
            resource.join(Resource_.assignment).get(Assignment_.score),
            resource.join(Resource_.assignment).join(Assignment_.task).get(AbstractBaseEntity_.id),
            resource.join(Resource_.assignment).join(Assignment_.task).get(Task_.title),
            resource.get(Resource_.folder),
            resource.get(Resource_.name),
            resource.get(Resource_.path),
            resource.join(Resource_.data).get(ResourceData_.mediaType),
            resource.join(Resource_.data).get(ResourceData_.size),
            // FIXME: [performance] are these joins performant enough? (resource *:1 creator *:1
            // user)
            spaceMemberProjector.project(resource.join(Resource_.creator), cb),
            resource.get(Resource_.createdAt)));
    final CursoredPage<ResourceEntityDtoPartial> resourcesPartial =
        super.findAll(
            resource,
            query,
            cq,
            r -> new ResourceCursor(r.id, r.name.getText(), r.size, r.createdAt));

    // fetch the labels
    final Set<Long> resourceIds =
        resourcesPartial.getData().stream()
            .map(ResourceEntityDtoPartial::taskId)
            .collect(Collectors.toSet());
    final Map<Long, Set<LabelEntityDto>> taskLabels = taskUtils.getTaskLabels(resourceIds, em);

    // build the complete page
    final List<ResourceEntityDto> resources = new ArrayList<>();
    for (ResourceEntityDtoPartial resourcePartial : resourcesPartial.getData()) {
      final Set<LabelEntityDto> labels = taskLabels.get(resourcePartial.taskId);
      resources.add(
          new ResourceEntityDto(
              resourcePartial.id,
              resourcePartial.resourceId,
              resourcePartial.assignmentId,
              resourcePartial.assignmentScore,
              resourcePartial.taskTitle,
              resourcePartial.folder,
              resourcePartial.name,
              resourcePartial.path,
              resourcePartial.mediaType,
              resourcePartial.size,
              labels != null ? labels : emptySet(),
              resourcePartial.creator,
              resourcePartial.createdAt));
    }

    return CursoredPage.<ResourceEntityDto>newBuilder()
        .data(resources)
        .nextCursor(resourcesPartial.nextCursor())
        .build();
  }

  public record ResourceEntityDtoPartial(
      @Nonnull Long id,
      @Nonnull ResourceId resourceId,
      @Nonnull AssignmentId assignmentId,
      @Nonnull AssignmentScore assignmentScore,
      @Nonnull Long taskId,
      @Nonnull TaskTitle taskTitle,
      @Nonnull Boolean folder,
      @Nonnull ResourceName name,
      @Nonnull ResourcePath path,
      @Nullable String mediaType,
      @Nonnull Integer size,
      @Nonnull SpaceMemberEntityDto creator,
      @Nonnull Instant createdAt)
      implements EntityDto {}
}
