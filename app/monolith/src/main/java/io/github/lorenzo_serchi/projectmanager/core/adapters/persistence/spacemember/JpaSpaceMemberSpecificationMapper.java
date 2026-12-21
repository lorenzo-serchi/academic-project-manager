/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment.JpaAssignmentSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.teammember.JpaTeamMemberSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.JpaUserSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentAdvisory_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByAdvisorToAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByAvailableActiveAdvisoriesGreaterThanOrEqualTo;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByJoinedAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByJoinedBefore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByLeft;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.BySpaceDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByTeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByUser;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.ByUserIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;

@ApplicationScoped
public class JpaSpaceMemberSpecificationMapper
    extends JpaBaseSpecificationMapper<SpaceMember, Long> {

  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;
  private final JpaUserSpecificationMapper jpaUserSpecificationMapper;
  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;
  private final JpaTeamMemberSpecificationMapper jpaTeamMemberSpecificationMapper;

  @Inject
  public JpaSpaceMemberSpecificationMapper(
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper,
      @Nonnull JpaUserSpecificationMapper jpaUserSpecificationMapper,
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper,
      @Nonnull JpaTeamMemberSpecificationMapper jpaTeamMemberSpecificationMapper) {
    super(SpaceMember.class);
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
    this.jpaUserSpecificationMapper = jpaUserSpecificationMapper;
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
    this.jpaTeamMemberSpecificationMapper = jpaTeamMemberSpecificationMapper;
  }

  public @Nonnull Subquery<Long> getSpaceMemberDbIdsMatching(
      @Nonnull Specification<SpaceMember> spaceMemberSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        spaceMemberSpecification,
        spaceMember -> spaceMember.get(AbstractBaseEntity_.id),
        Long.class,
        ctx,
        cb);
  }

  public @Nonnull Subquery<Space> getSpaceOfSpaceMembersMatching(
      @Nonnull Specification<SpaceMember> spaceMemberSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    final Subquery<Space> sq = ctx.subquery(Space.class);
    final Root<SpaceMember> spaceMember = sq.from(SpaceMember.class);
    return sq.select(spaceMember.get(SpaceMember_.space))
        .where(toCriteriaPredicateInternal(spaceMemberSpecification, spaceMember, cb, ctx));
  }

  @Override
  protected final @Nonnull JpaSpecification<SpaceMember> toJpaSpecification(
      @Nonnull LeafSpecification<SpaceMember> spec) {
    if (spec instanceof SpaceMemberSpecification spaceMemberSpecification) {
      return switch (spaceMemberSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByRole byRole -> toJpa(byRole);
        case ByAvailableActiveAdvisoriesGreaterThanOrEqualTo
                byAvailableActiveAdvisoriesGreaterThanOrEqualTo ->
            toJpa(byAvailableActiveAdvisoriesGreaterThanOrEqualTo);
        case ByJoinedBefore byJoinedBefore -> toJpa(byJoinedBefore);
        case ByJoinedAfterOrAt byJoinedAfterOrAt -> toJpa(byJoinedAfterOrAt);
        case ByLeft byLeft -> toJpa(byLeft);
        case ByAdvisorToAssignment byAdvisorToAssignment -> toJpa(byAdvisorToAssignment);
        case ByTeamMember byTeamMember -> toJpa(byTeamMember);
        case ByUser byUser -> toJpa(byUser);
        case ByUserIdIn byUserIdIn -> toJpa(byUserIdIn);
        case BySpace bySpace -> toJpa(bySpace);
        case BySpaceDbIdIn bySpaceDbIdIn -> toJpa(bySpaceDbIdIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByIdIn s) {
    return (spaceMember, cb, ctx) -> spaceMember.get(SpaceMember_.spaceMemberId).in(s.ids());
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByDbIdIn s) {
    return (spaceMember, cb, ctx) ->
        spaceMember.get(AbstractBaseEntity_.id).in(s.spaceMembersDbIds());
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByRole s) {
    return (spaceMember, cb, ctx) -> cb.equal(spaceMember.get(SpaceMember_.role), s.role());
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(
      @Nonnull ByAvailableActiveAdvisoriesGreaterThanOrEqualTo s) {
    return (spaceMember, cb, ctx) -> {
      final Path<Integer> activeAdvisoriesLimit =
          spaceMember.get(SpaceMember_.activeAdvisoriesLimit);
      final Path<Integer> activeAdvisoriesCount =
          spaceMember.get(SpaceMember_.activeAdvisoriesCount);

      // FIXME [bug] handle possible NULL values
      return cb.greaterThanOrEqualTo(
          cb.diff(activeAdvisoriesLimit, activeAdvisoriesCount), s.count());
    };
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByJoinedBefore s) {
    return (spaceMember, cb, ctx) ->
        cb.lessThan(spaceMember.get(SpaceMember_.joinedAt), s.instant());
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByJoinedAfterOrAt s) {
    return (spaceMember, cb, ctx) ->
        cb.greaterThanOrEqualTo(spaceMember.get(SpaceMember_.joinedAt), s.instant());
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByLeft s) {
    return (spaceMember, cb, ctx) ->
        s.value()
            ? spaceMember.get(SpaceMember_.leftAt).isNotNull()
            : spaceMember.get(SpaceMember_.leftAt).isNull();
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByUserIdIn s) {
    return (spaceMember, cb, ctx) -> spaceMember.get(SpaceMember_.userId).in(s.userIds());
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByAdvisorToAssignment s) {
    return (spaceMember, cb, ctx) ->
        ctx.join(spaceMember, SpaceMember_.advisories, JoinType.LEFT)
            .get(AssignmentAdvisory_.assignment)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                    s.assignmentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByTeamMember s) {
    return (spaceMember, cb, ctx) ->
        ctx.join(spaceMember, SpaceMember_.teamMemberships, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaTeamMemberSpecificationMapper.getTeamMemberDbIdsMatching(
                    s.teamMemberSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull ByUser s) {
    return (spaceMember, cb, ctx) ->
        spaceMember
            .get(SpaceMember_.user)
            .get(AbstractBaseEntity_.id)
            .in(jpaUserSpecificationMapper.getUserDbIdsMatching(s.userSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull BySpace s) {
    return (spaceMember, cb, ctx) ->
        spaceMember
            .get(SpaceMember_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<SpaceMember> toJpa(@Nonnull BySpaceDbIdIn s) {
    return (spaceMember, cb, ctx) ->
        spaceMember.get(SpaceMember_.space).get(AbstractBaseEntity_.id).in(s.spaceDbIds());
  }
}
