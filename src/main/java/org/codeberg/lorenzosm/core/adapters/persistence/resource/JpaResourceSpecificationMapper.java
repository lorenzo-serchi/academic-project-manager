/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.resource;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Expression;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.task.JpaTaskUtils;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByAssignmentWhereUserIsAdvisor;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByMediaType;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByNameContains;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByPublished;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByResourceIdIn;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.BySpaceWhereUserIsOrganizer;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByTaskWhereUserIsTeamMember;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData_;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName_;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource_;
import org.codeberg.lorenzosm.core.domain.model.task.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;

@Dependent
public class JpaResourceSpecificationMapper extends JpaBaseSpecificationMapper<Resource> {

  private final JpaTaskUtils taskUtils;
  private final JpaSpaceUtils spaceUtils;

  public JpaResourceSpecificationMapper(
      @Nonnull JpaTaskUtils taskUtils, @Nonnull JpaSpaceUtils spaceUtils) {
    this.taskUtils = taskUtils;
    this.spaceUtils = spaceUtils;
  }

  @Override
  protected final @Nonnull JpaSpecification<Resource> toJpaSpecification(
      @Nonnull LeafSpecification<Resource> specification) {
    if (specification instanceof ResourceSpecification resourceSpecification) {
      return switch (resourceSpecification) {
        case ByResourceIdIn byResourceIdIn -> toJpa(byResourceIdIn);
        case ByMediaType byMediaType -> toJpa(byMediaType);
        case ByNameContains byNameContains -> toJpa(byNameContains);
        case ByPublished byPublished -> toJpa(byPublished);
        case BySpaceWhereUserIsOrganizer bySpaceWhereUserIsOrganizer ->
            toJpa(bySpaceWhereUserIsOrganizer);
        case ByAssignmentWhereUserIsAdvisor byAssignmentWhereUserIsAdvisor ->
            toJpa(byAssignmentWhereUserIsAdvisor);
        case ByTaskWhereUserIsTeamMember byTaskWhereUserIsTeamMember ->
            toJpa(byTaskWhereUserIsTeamMember);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + specification);
    }
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByResourceIdIn s) {
    return (resource, cq, cb) ->
        resource.get(Resource_.resourceId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByMediaType s) {
    return (resource, cq, cb) ->
        cb.equal(resource.get(Resource_.data).get(ResourceData_.mediaType), s.mediaType());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByNameContains s) {
    return (resource, cq, cb) -> {
      final Expression<String> resourceName =
          cb.lower(resource.get(Resource_.name).get(ResourceName_.nameText));
      final String pattern = JpaUtils.getSubstringPattern(s.substring(), '#', true);
      return cb.like(resourceName, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByPublished s) {
    return (resource, cq, cb) -> cb.equal(
        // FIXME: [performance] denormalize
        resource.join(Resource_.task).join(Task_.assignment).get(Assignment_.published), s.value());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull BySpaceWhereUserIsOrganizer s) {
    return (resource, cq, cb) ->
        resource.join(Resource_.task).get(Task_.space)
            .in(spaceUtils.getSpacesWhereUserIsOrganizer(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByAssignmentWhereUserIsAdvisor s) {
    return (resource, cq, cb) ->
        resource.get(Resource_.task).in(taskUtils.getTasksWhereUserIsAdvisor(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByTaskWhereUserIsTeamMember s) {
    return (resource, cq, cb) ->
        resource.join(Resource_.task).get(Task_.space)
            .in(taskUtils.getTasksWhereUserIsTeamMember(s.userId(), cq, cb));
  }
}