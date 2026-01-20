/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestStatus;
import org.codeberg.lorenzosm.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface RequestSpecification extends LeafSpecification<Request> {

  static @Nonnull ByRequesterFullNameContains requesterFullNameContains(@Nonnull String substring) {
    return new ByRequesterFullNameContains(substring);
  }

  static @Nonnull BySpaceIdOfRequestIn spaceOfTheRequestHasIdIn(@Nonnull Set<SpaceId> spaceIds) {
    return new BySpaceIdOfRequestIn(spaceIds);
  }

  static @Nonnull ByRequestIdIn requestIdIs(@Nonnull RequestId id) {
    return new ByRequestIdIn(Set.of(id));
  }

  static @Nonnull ByRequestIdIn requestIdIsIn(@Nonnull Set<RequestId> ids) {
    return new ByRequestIdIn(ids);
  }

  static @Nonnull BySpaceIdIn spaceOfRequestHasIdIn(@Nonnull Set<SpaceId> spaceIds) {
    return new BySpaceIdIn(spaceIds);
  }

  static @Nonnull ByCreatedAfterOrAt requestIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore requestIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByTypeIs typeOfRequestIs(@Nonnull RequestType type) {
    return new ByTypeIs(type);
  }

  static @Nonnull ByStatusIs statusOfRequestIs(@Nonnull RequestStatus status) {
    return new ByStatusIs(status);
  }

  static @Nonnull ByReviewed requestReviewedStatusIs(boolean value) {
    return new ByReviewed(value);
  }

  static @Nonnull ByReviewerUserIdIn reviewerOfRequestHasUserId(@Nonnull UserId userId) {
    return new ByReviewerUserIdIn(Set.of(userId));
  }

  static @Nonnull ByRequesterUserIdIn requesterOfRequestHasUserId(@Nonnull UserId userId) {
    return new ByRequesterUserIdIn(Set.of(userId));
  }

  static @Nonnull ByUserIsOrganizerOfSpace organizerOfSpaceOfTheRequestHasId(
      @Nonnull UserId userId) {
    return new ByUserIsOrganizerOfSpace(userId);
  }

  record ByRequesterFullNameContains(@Nonnull String substring) implements RequestSpecification {}

  record BySpaceIdOfRequestIn(@Nonnull Set<SpaceId> spaceIds) implements RequestSpecification {}

  record ByRequestIdIn(@Nonnull Set<RequestId> ids) implements RequestSpecification {}

  record BySpaceIdIn(@Nonnull Set<SpaceId> spaceIds) implements RequestSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements RequestSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements RequestSpecification {}

  record ByTypeIs(@Nonnull RequestType type) implements RequestSpecification {}

  record ByStatusIs(@Nonnull RequestStatus status) implements RequestSpecification {}

  record ByReviewed(boolean value) implements RequestSpecification {}

  record ByReviewerUserIdIn(@Nonnull Set<UserId> userIds) implements RequestSpecification {}

  record ByRequesterUserIdIn(@Nonnull Set<UserId> userIds) implements RequestSpecification {}

  record ByUserIsOrganizerOfSpace(@Nonnull UserId userId) implements RequestSpecification {}
}
