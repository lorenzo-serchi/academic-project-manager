/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface RequestSpecification extends LeafSpecification<Request> {

  static @Nonnull ByIdIn requestIdIs(@Nonnull RequestIdExt id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByIdIn requestIdIsIn(@Nonnull Set<RequestIdExt> ids) {
    return new ByIdIn(ids);
  }

  static @Nonnull ByCreatedAfterOrAt requestIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore requestIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByTypeIsIn typeOfTheRequestIs(@Nonnull RequestType type) {
    return new ByTypeIsIn(Set.of(type));
  }

  static @Nonnull ByTypeIsIn typeOfTheRequestIsIn(@Nonnull Set<RequestType> types) {
    return new ByTypeIsIn(Set.copyOf(types));
  }

  static @Nonnull ByTypeIsIn typeOfTheRequestIsIn(@Nonnull RequestType... types) {
    return new ByTypeIsIn(Set.of(types));
  }

  static @Nonnull ByStatusIn statusOfRequestIs(@Nonnull RequestStatus status) {
    return new ByStatusIn(Set.of(status));
  }

  static @Nonnull ByStatusIn requestIsPending() {
    return new ByStatusIn(RequestStatus.getPendingStates());
  }

  static @Nonnull ByStatusIn requestIsNotPending() {
    return new ByStatusIn(RequestStatus.getNotPendingStates());
  }

  static @Nonnull ByStatusIn requestPendingStatusIs(boolean value) {
    return value ? requestIsPending() : requestIsNotPending();
  }

  static @Nonnull ByStatusIn requestIsReviewed() {
    return new ByStatusIn(RequestStatus.getReviewedStates());
  }

  static @Nonnull ByStatusIn requestIsNotReviewed() {
    return new ByStatusIn(RequestStatus.getNotReviewedStates());
  }

  static @Nonnull ByStatusIn requestReviewedStatusIs(boolean value) {
    return value ? requestIsReviewed() : requestIsNotReviewed();
  }

  static @Nonnull ByRequester requesterFullNameContains(@Nonnull String substring) {
    return new ByRequester(SpaceMemberSpecification.spaceMemberFullNameContains(substring));
  }

  static @Nonnull ByRequester requesterHasUserId(@Nonnull UserIdExt userId) {
    return new ByRequester(SpaceMemberSpecification.spaceMemberUserIdIs(userId));
  }

  static @Nonnull ByReviewer reviewerHasUserId(@Nonnull UserIdExt userId) {
    return new ByReviewer(SpaceMemberSpecification.spaceMemberUserIdIs(userId));
  }

  static @Nonnull ByTargetTeam targetTeamHasId(@Nonnull TeamIdExt teamId) {
    return new ByTargetTeam(TeamSpecification.teamIdIs(teamId));
  }

  static @Nonnull ByTargetTask targetTaskHasId(@Nonnull TaskIdExt taskId) {
    return new ByTargetTask(TaskSpecification.taskIdIs(taskId));
  }

  static @Nonnull BySpace spaceOfRequestHasIdIn(@Nonnull Set<SpaceIdExt> spaceIds) {
    return new BySpace(SpaceSpecification.spaceIdIsIn(spaceIds));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheRequest(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  record ByIdIn(@Nonnull Set<RequestIdExt> ids) implements RequestSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements RequestSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements RequestSpecification {}

  record ByTypeIsIn(@Nonnull Set<RequestType> types) implements RequestSpecification {}

  record ByStatusIn(@Nonnull Set<RequestStatus> states) implements RequestSpecification {}

  record ByRequester(@Nonnull Specification<SpaceMember> requesterSpecification)
      implements RequestSpecification {}

  record ByReviewer(@Nonnull Specification<SpaceMember> reviewerSpecification)
      implements RequestSpecification {}

  record ByTargetTeam(@Nonnull Specification<Team> teamSpecification)
      implements RequestSpecification {}

  record ByTargetTask(@Nonnull Specification<Task> taskSpecification)
      implements RequestSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements RequestSpecification {}
}
