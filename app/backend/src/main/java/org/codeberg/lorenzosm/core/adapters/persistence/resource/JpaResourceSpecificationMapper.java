/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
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
import org.codeberg.lorenzosm.core.adapters.persistence.assignment.JpaAssignmentUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByAssignmentIdIn;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByAssignmentWhereUserIsAdvisor;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByAssignmentWhereUserIsTeamMember;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByCreator;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByMediaType;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByNameContains;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByParentFolderIs;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByPath;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByPublished;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByResourceIdIn;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByResourceLabelIn;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByRootOnly;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByScoreGreaterThanOrEqualTo;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.ByScoreLessThan;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.BySpaceWhereUserIsMember;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceSpecification.BySpaceWhereUserIsOrganizer;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore_;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.label.Label_;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData_;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName_;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource_;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;

@Dependent
public class JpaResourceSpecificationMapper extends JpaBaseSpecificationMapper<Resource> {

  private final JpaAssignmentUtils assignmentUtils;
  private final JpaSpaceUtils spaceUtils;
  private final JpaUtils jpaUtils;

  public JpaResourceSpecificationMapper(
      @Nonnull JpaAssignmentUtils assignmentUtils,
      @Nonnull JpaSpaceUtils spaceUtils,
      @Nonnull JpaUtils jpaUtils) {
    this.assignmentUtils = assignmentUtils;
    this.spaceUtils = spaceUtils;
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected final @Nonnull JpaSpecification<Resource> toJpaSpecification(
      @Nonnull LeafSpecification<Resource> specification) {
    if (specification instanceof ResourceSpecification resourceSpecification) {
      return switch (resourceSpecification) {
        case ByAssignmentIdIn byAssignmentIdIn -> toJpa(byAssignmentIdIn);
        case ByResourceIdIn byResourceIdIn -> toJpa(byResourceIdIn);
        case ByMediaType byMediaType -> toJpa(byMediaType);
        case ByNameContains byNameContains -> toJpa(byNameContains);
        case ByPath byPath -> toJpa(byPath);
        case ByParentFolderIs byParentFolderIs -> toJpa(byParentFolderIs);
        case ByRootOnly byRootOnly -> toJpa(byRootOnly);
        case ByPublished byPublished -> toJpa(byPublished);
        case ByCreator byCreator -> toJpa(byCreator);
        case ByResourceLabelIn byResourceLabelIn -> toJpa(byResourceLabelIn);
        case ByScoreGreaterThanOrEqualTo byScoreGreaterThanOrEqualTo ->
            toJpa(byScoreGreaterThanOrEqualTo);
        case ByScoreLessThan byScoreLessThan -> toJpa(byScoreLessThan);
        case BySpaceWhereUserIsMember bySpaceWhereUserIsMember -> toJpa(bySpaceWhereUserIsMember);
        case BySpaceWhereUserIsOrganizer bySpaceWhereUserIsOrganizer ->
            toJpa(bySpaceWhereUserIsOrganizer);
        case ByAssignmentWhereUserIsAdvisor byAssignmentWhereUserIsAdvisor ->
            toJpa(byAssignmentWhereUserIsAdvisor);
        case ByAssignmentWhereUserIsTeamMember byAssignmentWhereUserIsTeamMember ->
            toJpa(byAssignmentWhereUserIsTeamMember);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + specification);
    }
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByAssignmentIdIn s) {
    return (resource, cq, cb) ->
        resource.join(Resource_.assignment).get(Assignment_.assignmentId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByResourceIdIn s) {
    return (resource, cq, cb) -> resource.get(Resource_.resourceId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByMediaType s) {
    return (resource, cq, cb) ->
        cb.equal(resource.get(Resource_.data).get(ResourceData_.mediaType), s.mediaType());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByNameContains s) {
    return (resource, cq, cb) -> {
      final Expression<String> resourceName =
          cb.lower(resource.get(Resource_.name).get(ResourceName_.nameText));
      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);
      return cb.like(resourceName, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByPath s) {
    return (resource, cq, cb) -> cb.equal(resource.get(Resource_.path), s.path());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByParentFolderIs s) {
    return (resource, cq, cb) ->
        cb.equal(
            resource.join(Resource_.parentFolder).get(Resource_.resourceId), s.parentFolderId());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByRootOnly s) {
    return (resource, cq, cb) ->
        s.value() ? resource.get(Resource_.parentFolder).isNull() : cb.conjunction();
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (resource, cq, cb) ->
        cb.greaterThanOrEqualTo(resource.get(Resource_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByCreatedBefore s) {
    return (resource, cq, cb) -> cb.lessThan(resource.get(Resource_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByPublished s) {
    return (resource, cq, cb) ->
        cb.equal(
            // FIXME: [performance] denormalize
            resource.join(Resource_.assignment).get(Assignment_.published), s.value());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByCreator s) {
    return (resource, cq, cb) -> cb.equal(resource.get(Resource_.creatorUserId), s.userId());
  }

  // TODO: [test] what if no score
  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByScoreGreaterThanOrEqualTo s) {
    return (resource, cq, cb) ->
        cb.greaterThanOrEqualTo(
            resource.join(Resource_.assignment).get(Assignment_.score).get(AssignmentScore_.value),
            s.value());
  }

  // TODO: [test] what if no score
  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByScoreLessThan s) {
    return (resource, cq, cb) ->
        cb.lessThan(
            resource.join(Resource_.assignment).get(Assignment_.score).get(AssignmentScore_.value),
            s.value());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByResourceLabelIn s) {
    return (resource, cq, cb) ->
        resource.join(Resource_.labels).get(Label_.labelId).in(s.labelIds());
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull BySpaceWhereUserIsMember s) {
    return (resource, cq, cb) ->
        resource
            // FIXME: [performance] denormalize
            .join(Resource_.assignment)
            .join(Assignment_.task)
            .get(Task_.space)
            .in(spaceUtils.getSpacesWhereUserIsMember(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull BySpaceWhereUserIsOrganizer s) {
    return (resource, cq, cb) ->
        resource
            .join(Resource_.assignment)
            .join(Assignment_.task)
            .get(Task_.space)
            .in(spaceUtils.getSpacesWhereUserIsOrganizer(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByAssignmentWhereUserIsAdvisor s) {
    return (resource, cq, cb) ->
        resource
            .get(Resource_.assignment)
            .in(assignmentUtils.getAssignmentsWhereUserIsAdvisor(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Resource> toJpa(@Nonnull ByAssignmentWhereUserIsTeamMember s) {
    return (resource, cq, cb) ->
        resource
            .get(Resource_.assignment)
            .in(assignmentUtils.getAssignmentsWhereUserIsTeamMember(s.userId(), cq, cb));
  }
}
