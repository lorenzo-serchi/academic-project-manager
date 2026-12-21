/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Subquery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task.JpaTaskSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.team.JpaTeamSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.ByCreatedAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.ByCreatedBefore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.ByRequester;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.ByReviewer;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.ByStatusIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.ByTargetTask;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.ByTargetTeam;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.ByTypeIsIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamJoinRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamJoinRequest_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamVerificationRequest_;

@ApplicationScoped
public class JpaRequestSpecificationMapper extends JpaBaseSpecificationMapper<Request, Long> {

  private final JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper;
  private final JpaTeamSpecificationMapper jpaTeamSpecificationMapper;
  private final JpaTaskSpecificationMapper jpaTaskSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaRequestSpecificationMapper(
      @Nonnull JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper,
      @Nonnull JpaTeamSpecificationMapper jpaTeamSpecificationMapper,
      @Nonnull JpaTaskSpecificationMapper jpaTaskSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(Request.class);
    this.jpaSpaceMemberSpecificationMapper = jpaSpaceMemberSpecificationMapper;
    this.jpaTeamSpecificationMapper = jpaTeamSpecificationMapper;
    this.jpaTaskSpecificationMapper = jpaTaskSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  @Override
  protected final @Nonnull JpaSpecification<Request> toJpaSpecification(
      @Nonnull LeafSpecification<Request> specification) {
    if (specification instanceof RequestSpecification requestSpecification) {
      return switch (requestSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByTypeIsIn byTypeIsIn -> toJpa(byTypeIsIn);
        case ByStatusIn byStatusIn -> toJpa(byStatusIn);
        case ByRequester byRequester -> toJpa(byRequester);
        case ByReviewer byReviewer -> toJpa(byReviewer);
        case ByTargetTeam byTargetTeam -> toJpa(byTargetTeam);
        case ByTargetTask byTargetTask -> toJpa(byTargetTask);
        case BySpace bySpace -> toJpa(bySpace);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + specification);
    }
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByIdIn s) {
    return (request, cb, ctx) -> request.get(Request_.requestId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (request, cb, ctx) ->
        cb.greaterThanOrEqualTo(request.get(Request_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByCreatedBefore s) {
    return (request, cb, ctx) -> cb.lessThan(request.get(Request_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByTypeIsIn s) {
    return (request, cb, ctx) -> request.get(Request_.type).in(s.types());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByStatusIn s) {
    return (request, cb, ctx) -> request.get(Request_.status).in(s.states());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByRequester s) {
    return (request, cb, ctx) ->
        request
            .get(Request_.requester)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaSpaceMemberSpecificationMapper.getSpaceMemberDbIdsMatching(
                    s.requesterSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByReviewer s) {
    return (request, cb, ctx) ->
        ctx.join(request, Request_.reviewer, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaSpaceMemberSpecificationMapper.getSpaceMemberDbIdsMatching(
                    s.reviewerSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByTargetTeam s) {
    return (request, cb, ctx) -> {
      final Subquery<Long> targetTeamDbIds =
          jpaTeamSpecificationMapper.getTeamDbIdsMatching(s.teamSpecification(), ctx, cb);
      return cb.or(
          cb.treat(request, TeamJoinRequest.class)
              .get(TeamJoinRequest_.team)
              .get(AbstractBaseEntity_.id)
              .in(targetTeamDbIds),
          cb.treat(request, TeamVerificationRequest.class)
              .get(TeamVerificationRequest_.team)
              .get(AbstractBaseEntity_.id)
              .in(targetTeamDbIds));
    };
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByTargetTask s) {
    return (request, cb, ctx) ->
        cb.treat(request, TaskAssignmentRequest.class)
            .get(TaskAssignmentRequest_.task)
            .get(AbstractBaseEntity_.id)
            .in(jpaTaskSpecificationMapper.getTaskDbIdsMatching(s.taskSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull BySpace s) {
    return (request, cb, ctx) ->
        request
            .get(Request_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }
}
