/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resourceaction;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment.JpaAssignmentSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.ByAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.ByTimestampAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.ByTypeIsIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction_;

@ApplicationScoped
public class JpaResourceActionSpecificationMapper
    extends JpaBaseSpecificationMapper<ResourceAction, Long> {

  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaResourceActionSpecificationMapper(
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(ResourceAction.class);
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  @Override
  protected final @Nonnull JpaSpecification<ResourceAction> toJpaSpecification(
      @Nonnull LeafSpecification<ResourceAction> spec) {
    if (spec instanceof ResourceActionSpecification resourceActionSpecification) {
      return switch (resourceActionSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByTimestampAfterOrAt byTimestampAfterOrAt -> toJpa(byTimestampAfterOrAt);
        case ByTypeIsIn byTypeIsIn -> toJpa(byTypeIsIn);
        case ByAssignment byAssignment -> toJpa(byAssignment);
        case BySpace bySpace -> toJpa(bySpace);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<ResourceAction> toJpa(@Nonnull ByIdIn s) {
    return (action, cb, ctx) -> action.get(ResourceAction_.actionId).in(s.ids());
  }

  private @Nonnull JpaSpecification<ResourceAction> toJpa(@Nonnull ByTimestampAfterOrAt s) {
    return (action, cb, ctx) ->
        cb.greaterThanOrEqualTo(action.get(ResourceAction_.timestamp), s.instant());
  }

  private @Nonnull JpaSpecification<ResourceAction> toJpa(@Nonnull ByTypeIsIn s) {
    return (action, cb, ctx) -> action.get(ResourceAction_.type).in(s.types());
  }

  private @Nonnull JpaSpecification<ResourceAction> toJpa(@Nonnull ByAssignment s) {
    return (action, cb, ctx) ->
        ctx.join(action, ResourceAction_.resource)
            .get(Resource_.assignment)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                    s.assignmentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<ResourceAction> toJpa(@Nonnull BySpace s) {
    return (action, cb, ctx) ->
        ctx.join(action, ResourceAction_.resource)
            .get(Resource_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }
}
