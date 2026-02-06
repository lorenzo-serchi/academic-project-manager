/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.JoinType;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserUtils;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.ByRequestIdIn;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.ByRequesterFullNameContains;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.ByRequesterUserIdIn;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.ByReviewed;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.ByReviewerUserIdIn;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.BySpaceIdIn;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.BySpaceIdOfRequestIn;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.ByStatusIs;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.ByTypeIs;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.ByUserIsOrganizerOfSpace;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.Request_;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;

@Dependent
public class JpaRequestSpecificationMapper extends JpaBaseSpecificationMapper<Request> {

  private final JpaUserUtils userUtils;

  JpaRequestSpecificationMapper(@Nonnull JpaUserUtils userUtils) {
    this.userUtils = userUtils;
  }

  @Override
  protected final @Nonnull JpaSpecification<Request> toJpaSpecification(
      @Nonnull LeafSpecification<Request> specification) {
    if (specification instanceof RequestSpecification requestSpecification) {
      return switch (requestSpecification) {
        case ByRequesterFullNameContains byRequesterFullNameContains ->
            toJpa(byRequesterFullNameContains);
        case BySpaceIdOfRequestIn bySpaceIdOfRequestIn -> toJpa(bySpaceIdOfRequestIn);
        case ByRequestIdIn byRequestIdIn -> toJpa(byRequestIdIn);
        case BySpaceIdIn bySpaceIdIn -> toJpa(bySpaceIdIn);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByTypeIs byTypeIs -> toJpa(byTypeIs);
        case ByStatusIs byStatusIs -> toJpa(byStatusIs);
        case ByReviewed byReviewed -> toJpa(byReviewed);
        case ByReviewerUserIdIn byReviewerUserIdIn -> toJpa(byReviewerUserIdIn);
        case ByRequesterUserIdIn byRequesterUserIdIn -> toJpa(byRequesterUserIdIn);
        case ByUserIsOrganizerOfSpace byUserIsOrganizerOfSpace -> toJpa(byUserIsOrganizerOfSpace);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + specification);
    }
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByRequesterFullNameContains s) {
    return (request, cq, cb) ->
        request
            .get(Request_.requester)
            .in(userUtils.usersWhereFullNameContainsSubstring(s.substring(), cq, cb));
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull BySpaceIdOfRequestIn s) {
    return (request, cq, cb) -> request.join(Request_.space).get(Space_.spaceId).in(s.spaceIds());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByRequestIdIn s) {
    return (request, cq, cb) -> request.get(Request_.requestId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull BySpaceIdIn s) {
    return (request, cq, cb) -> request.join(Request_.space).get(Space_.spaceId).in(s.spaceIds());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByTypeIs s) {
    return (request, cq, cb) -> cb.equal(request.get(Request_.type), s.type());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (request, cq, cb) ->
        cb.greaterThanOrEqualTo(request.get(Request_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByCreatedBefore s) {
    return (request, cq, cb) -> cb.lessThan(request.get(Request_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByStatusIs s) {
    return (request, cq, cb) -> cb.equal(request.get(Request_.status), s.status());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByReviewed s) {
    return (request, cq, cb) -> request.get(Request_.reviewedAt).isNull();
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByReviewerUserIdIn s) {
    return (request, cq, cb) ->
        request.join(Request_.reviewer, JoinType.LEFT).get(SpaceMember_.userId).in(s.userIds());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByRequesterUserIdIn s) {
    return (request, cq, cb) ->
        request.join(Request_.requester).get(SpaceMember_.userId).in(s.userIds());
  }

  private @Nonnull JpaSpecification<Request> toJpa(@Nonnull ByUserIsOrganizerOfSpace s) {
    return (request, cq, cb) ->
        cb.equal(request.join(Request_.space).get(Space_.organizerUserId), s.userId());
  }
}
